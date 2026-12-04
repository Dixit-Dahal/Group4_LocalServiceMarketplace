/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;
/**
 *
 * @author Kael
 */
import java.util.List;
import model.Service;

public interface Searchable {
    List<Service> search(String keyword);
}
