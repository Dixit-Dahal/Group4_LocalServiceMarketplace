package controller;

import DAO.BookingDao;
import DAO.BookingDao.Action;
import DAO.BookingDao.Job;
import DAO.MarketDao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** One controller per signed-in provider. The DAO rechecks state under lock. */
public final class BookingController {
    private final BookingDao dao = new BookingDao();
    private final int provider;

    public BookingController(int provider) { this.provider = provider; }

    public record Portal(String name, String profession, List<Job> jobs) {}
    public record Controls(boolean owned, boolean assigned, boolean enabled, boolean canCancel) {}

    public Portal load() throws SQLException {
        var jobs = dao.list(provider, true);
        var skills = MarketDao.entries(provider, MarketDao.Kind.Skill);
        String profession = skills.isEmpty() ? "Service provider" : skills.getFirst().title();
        return new Portal(dao.providerName(provider), profession, List.copyOf(jobs));
    }

    public Controls controls(Job job) {
        if (job == null || provider <= 0 || job.providerId() != provider)
            return new Controls(false, false, false, false);
        boolean assigned = "Assigned".equals(job.status());
        boolean confirmed = "Confirmed".equals(job.status());
        LocalDate today = LocalDate.now();
        boolean enabled = job.date() != null && (assigned && !job.date().isBefore(today)
                || confirmed && !job.date().isAfter(today));
        return new Controls(true, assigned, enabled, (assigned || confirmed) && job.paid() == null);
    }

    public Action action(Job job, boolean cancel) {
        if (cancel) return Action.CANCEL;
        return controls(job).assigned() ? Action.CONFIRM : Action.COMPLETE;
    }

    public void apply(Job job, Action action) throws SQLException {
        var state = controls(job);
        if (action == Action.CANCEL ? !state.canCancel() : !state.enabled() || action != action(job, false))
            throw new IllegalArgumentException("This action is unavailable. Refresh your bookings.");
        dao.act(provider, job, action);
    }
}