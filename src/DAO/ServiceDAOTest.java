/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import model.ServiceData;
import java.util.List;

/**
 *
 * @author asus
 */
public class ServiceDAOTest {
    public static void main(String[] args) {

        ServiceDAO serviceDAO = new ServiceDAO();

        List<ServiceData> services =
                serviceDAO.searchServices(1, "Plumbing", "Active");

        for (ServiceData service : services) {

            System.out.println("--------------------");
            System.out.println("ID: " + service.getServiceId());
            System.out.println("Title: " + service.getServiceTitle());
            System.out.println("Status: " + service.getStatus());
        }
    }
}
