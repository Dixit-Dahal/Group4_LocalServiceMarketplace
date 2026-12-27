package view;

/** Existing customer navigation uses the same editor as the GUI Builder form. */
public class Customer extends CustomerProfile {
    public Customer() { super(); }

    Customer(ServiceRequest home, int id) {
        super(home, id);
    }
}