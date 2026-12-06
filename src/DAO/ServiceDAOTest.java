/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import java.util.List;
import java.util.Scanner;
import model.Service;

/**
 *
 * @author Kael
 */
public class ServiceDAOTest {

    public static void main(String[] args) {

        ServiceDAO serviceDAO = new ServiceDAO();

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Provider ID: ");
        int providerId = scanner.nextInt();

        List<Service> services =
                serviceDAO.getServicesByProviderId(providerId);

        if (!services.isEmpty()) {

            System.out.println("\nProvider Services Found!");
            System.out.println("Provider ID: " + providerId);
            System.out.println("Total services: " + services.size());

            for (Service service : services) {

                System.out.println("----------------------------");
                System.out.println("Service ID: " + service.getServiceId());
                System.out.println("Service Name: " + service.getServiceName());
                System.out.println("Category: " + service.getCategory());
                System.out.println("Price: " + service.getPrice());
                System.out.println("Description: " + service.getDescription());
                System.out.println("Location: " + service.getLocation());
                System.out.println("Rating: " + service.getRating());
                System.out.println("Provider: " + service.getProviderName());
            }

        } else {
            System.out.println("No services found for this provider.");
        }

        scanner.close();
    }
}
