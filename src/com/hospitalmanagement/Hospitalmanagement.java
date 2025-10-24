package com.hospitalmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Scanner;


public class Hospitalmanagement {

private static final String url = "jdbc:mysql://localhost:3306/Hospital";
private static final String username ="root";
private static final String password = "surya.573";


public static void main(String[] args)
{

    try{
        Class.forName("com.mysql.cj.jdbc.Driver");
    }
    catch (Exception e)
    {

    }
    Scanner scn = new Scanner(System.in);
    try{
        Connection connection = DriverManager.getConnection(url,username,password);
        System.out.println("DB connected");

        Patient patient = new Patient(connection, scn);
        Doctors doctor = new Doctors(connection);

        while (true) {
            System.out.println("WELCOME TO SURYA HOSPITAL MANAGEMENT");
            System.out.println("1,Add Patient"); 
            System.out.println("2,View Patient"); 
            System.out.println("3,View Doctors");
            System.out.println("4,Book Appointment"); 
            System.out.println("5,Exit");
            
            System.out.println("Enter Your Choice:");
            if (!scn.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number between 1 and 5.");
                scn.next();         
                continue;   
            }
            int choice = scn.nextInt();

            switch(choice){

                case 1:patient.addPatient();
                break;
                case 2:patient.viewpatient();
                break;
                case 3:doctor.viewDoctor();
                break;
                case 4:bookappointment(patient, doctor, connection, scn);
                System.out.println();
                break;
                case 5:System.out.println("Thank you for using Surya Hospital Management!");
                return;
                default:System.out.println("Invalid input! Please enter a number between 1 and 5.");
                break;
            }
        }

    }
    catch (Exception e){
        e.printStackTrace();
    }
}


public static void bookappointment(Patient patient,Doctors doctors,Connection connection,Scanner scn) {
    System.out.println("Enter the Patient Id: ");
    int patientId = scn.nextInt();

    System.out.println("Enter the Patient Name: ");
    String patientname = scn.next();

    System.out.println("Enter the Doctor Id: ");
    int doctorid= scn.nextInt();

    System.out.println("Enter the Appointment Date(YYYY-MM-DD)");
    String appointmentdate=scn.next();
    java.sql.Date sqlDate = null;
    try {
        LocalDate ParsedDate = LocalDate.parse(appointmentdate);
        sqlDate = java.sql.Date.valueOf(ParsedDate);
        
    } catch (Exception e) {
        System.out.println("Invalid Date Format,Please Enter a Valid Date");
        return;
    }


    if (patient.getPatientID(patientId) && doctors.getdoctorid(doctorid)) {
        if (checkdoctoravailability(doctorid, appointmentdate, connection)) {
            try {
                String appointmentquery = "INSERT INTO appointments (patient_id, patient_name, doctor_id, appointment_date) VALUES (?, ?, ?, ?)";
                PreparedStatement p = connection.prepareStatement(appointmentquery);
                p.setInt(1, patientId);
                p.setString(2, patientname);
                p.setInt(3, doctorid);
                p.setDate(4, java.sql.Date.valueOf(appointmentdate)); 

                connection.setAutoCommit(true); 

                int rowsaffected = p.executeUpdate();
                if (rowsaffected > 0) {
                    System.out.println("Appointment Booked!");
                } else {
                    System.out.println("Failed to Book Appointment!");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Doctor not available on that date.");
        }
    } else {
        System.out.println("Invalid Patient ID or Doctor ID.");
    }

}
public static boolean checkdoctoravailability(int doctorid,String appointmentdate,Connection connection)
{
    try {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id =? AND appointment_date=?";
        PreparedStatement p = connection.prepareStatement(query);
        p.setInt(1, doctorid);
        p.setDate(2, java.sql.Date.valueOf(appointmentdate));
        ResultSet r= p.executeQuery();

        if(r.next()){
            int count=r.getInt(1);
            if (count==0){
                return true;
            }else{
                return false;
            }
        }

    } 
    catch (Exception e) {
        e.printStackTrace();
    }
    return false;
    

}

}
