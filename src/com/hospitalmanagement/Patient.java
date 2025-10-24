package com.hospitalmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class Patient {
    
    private Connection connection;
    private Scanner scn;

    public Patient(Connection connection,Scanner scn){
        this.connection = connection;
        this.scn=scn;
    }

    public void addPatient(){
        System.out.println("Enter the Patient Name:");
        String Name = scn.next();
        System.out.println("Enter the Patient Age:");
        int age= scn.nextInt();
        System.out.println("Enter Patient Gender:");
        String Gender=scn.next();


        try {
            
            String query = "INSERT INTO Patients(name,age,gender)VALUES(?,?,?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, Name);
            ps.setInt(2, age);
            ps.setString(3, Gender);

            int affectedrows = ps.executeUpdate(); 


                        if(affectedrows>0){
                            System.out.println("Patient added Successfully");
                        }
                        else{
                            System.out.println("Failed");
                        }
            }catch(Exception e){
                e.printStackTrace();
            }
    }



    public void viewpatient() throws SQLException{
        String query = "SELECT * FROM patients";
        try{
                PreparedStatement ps = connection.prepareStatement(query);
                ResultSet rs=ps.executeQuery();
                System.out.println("Patient Details:");
                System.out.println("_____*****_____");
                System.out.println("| Patient id | Name | Age | Gender |");

                
                while (rs.next()) { 
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    int age = rs.getInt("age");
                    String gender = rs.getString("gender");
                    System.out.printf("|%-12s|%-8s|%-8s|%-10s|\n",id,name,age,gender);
                    
                }
    

            }catch(Exception e){
                e.printStackTrace();
            }


    }
    public boolean getPatientID(int id){
        try{
                String query = "SELECT * FROM patients WHERE id =?";
                PreparedStatement ps = connection.prepareStatement(query);
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    return true;
                }else{
                    return false;
                }
        }catch(Exception e){
            e.printStackTrace(); 
        }
        return false;
        

    }
    
}
