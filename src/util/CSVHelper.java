package util;

import model.Contact;
import java.io.*;
import java.util.*;

public class CSVHelper {

    // Ekspor ke file CSV
    public static void exportToCSV(List<Contact> contacts, String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            pw.println("ID,Name,Phone,Category");
            for (Contact c : contacts) {
                pw.println(c.getId() + "," + c.getName() + "," + c.getPhone() + "," + c.getCategory());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Impor dari file CSV
    public static List<Contact> importFromCSV(String path) {
        List<Contact> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            br.readLine(); // lewati header
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) {
                    list.add(new Contact(data[1], data[2], data[3]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }
}
