/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.ServiceData;
import java.util.List;

/**
 *
 * @author asus
 */
public class ServiceControllerTest {
    public static void main(String[] args) {

        ServiceController serviceController = new ServiceController();

        // Test 1: Retrieve existing services
        System.out.println("=== RETRIEVING SERVICES ===");

        List<ServiceData> services =
                serviceController.getServicesByProvider(1);

        for (ServiceData service : services) {
            System.out.println(
                    service.getServiceId() + " - "
                    + service.getServiceTitle() + " - "
                    + service.getStatus()
            );
        }

        // Test 2: Add a valid service
        System.out.println("\n=== ADDING SERVICE ===");

        ServiceData newService = new ServiceData(
                1,
                "Electrical Installation",
                "Residential electrical installation and maintenance.",
                "Electrical",
                2500.00,
                null,
                "Active"
        );

        boolean added = serviceController.addService(newService);

        System.out.println("Add result: " + added);

        if (added) {
            System.out.println(
                    "Generated ID: " + newService.getServiceId()
            );
        }

        // Test 3: Test validation
        System.out.println("\n=== TESTING VALIDATION ===");

        ServiceData invalidService = new ServiceData(
                1,
                "",
                "This service has an invalid title.",
                "Electrical",
                2500.00,
                null,
                "Active"
        );

        boolean invalidResult =
                serviceController.addService(invalidService);

        System.out.println("Invalid service result: " + invalidResult);
    }
}
