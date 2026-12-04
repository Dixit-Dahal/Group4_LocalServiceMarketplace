/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author kael
 */
import model.Service;
import java.util.List;

public class TestServiceDAO {

    public static void main(String[] args) {

        ServiceDAO serviceDAO = new ServiceDAO();

        // Retrieve all services
        List<Service> services = serviceDAO.getAllServices();

        System.out.println("========== SETYU SERVICES ==========");

        if (services.isEmpty()) {
            System.out.println("No services found!");
        } else {

            for (Service service : services) {

                System.out.println("Service ID: "
                        + service.getServiceId());

                System.out.println("Name: "
                        + service.getServiceName());

                System.out.println("Category: "
                        + service.getCategory());

                System.out.println("Price: Rs. "
                        + service.getPrice());

                System.out.println("Location: "
                        + service.getLocation());

                System.out.println("Rating: "
                        + service.getRating());

                System.out.println("Provider: "
                        + service.getProviderName());

                System.out.println("--------------------------------");
            }
        }

        System.out.println("Total services: " + services.size());
    }
}
