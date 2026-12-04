/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Filters;

/**
 *
 * @author Kael
 */
import java.util.List;
import model.Service;

public abstract class ServiceFilter {

    public abstract List<Service> apply(List<Service> services);
}
