/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import DAO.ServiceDAO;
import model.ServiceData;
import java.util.List;

/**
 *
 * @author shresthashreejen
 */
public class ServiceDAOTest {
    public static void main(String[] args) {

        ServiceDAO dao = new ServiceDAO();

        // Test 1: Retrieve all active services.
        List<ServiceData> services =
                dao.getActiveServices();

        System.out.println("ACTIVE SERVICES:");

        for (ServiceData service : services) {

            System.out.println(
                    service.getServiceId() + " | "
                    + service.getTitle() + " | Rs. "
                    + service.getPrice()
            );
        }

        // Test 2: Search for plumbing.
        List<ServiceData> results =
                dao.searchServices("plumb");

        System.out.println("\nSEARCH RESULTS:");

        for (ServiceData service : results) {

            System.out.println(service.getTitle());
        }
    }
}
