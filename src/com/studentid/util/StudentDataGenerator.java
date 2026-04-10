package com.studentid.util;

import java.io.*;
import java.util.*;

/**
 * Utility to generate realistic student records and append them to students.txt.
 * Demonstrates: File I/O, Arrays, Random, String formatting, Loops.
 */
public class StudentDataGenerator {

    private static final Random random = new Random();

    // ── Name Pools ──────────────────────────────────────────────────
    private static final String[] MALE_NAMES = {
        "Aakash","Abhinav","Aditya","Ajay","Akash","Amrit","Anand","Anil","Anish","Arjun",
        "Ashok","Bala","Bharath","Chandra","Deva","Dharan","Dhinesh","Ezhil","Ganesh","Gokul",
        "Hari","Harish","Ishaan","Jagan","Jeeva","Karthik","Kavish","Kishore","Krishna","Kumar",
        "Lakshman","Lokesh","Madan","Mahesh","Manoj","Mohan","Mukesh","Nandha","Naveen","Nithish",
        "Pavan","Prabhu","Prakash","Pranav","Prasanth","Raghu","Rahul","Rajesh","Ravi","Rohan",
        "Sachin","Sanjay","Sarath","Senthil","Shankar","Siva","Sunil","Surya","Tharun","Varun",
        "Venu","Vighnesh","Vijay","Vikram","Vinoth","Vishal","Vivek","Yashwanth","Yuvan","Sathish",
        "Dinesh","Gowtham","Jayant","Kavin","Logesh","Madhan","Navin","Pradeep","Rajan","Sriram",
        "Suresh","Thiru","Udhay","Vimal","Yokesh","Aravind","Balaji","Chandru","Deepan","Elango",
        "Feroz","Gautam","Harikrishnan","Iniyan","Jayanth","Kalyan","Lohith","Mithra","Nirmal","Oviya"
    };

    private static final String[] FEMALE_NAMES = {
        "Aarthi","Abinaya","Akshaya","Amudha","Anitha","Archana","Bhavani","Brindha","Chitra","Deepa",
        "Divya","Durga","Eswari","Fathima","Gayathri","Geetha","Harini","Hema","Indira","Janani",
        "Jaya","Kala","Kalpana","Kavitha","Keerthi","Lavanya","Madhu","Malathi","Meena","Mohana",
        "Nandini","Nithya","Oviya","Pooja","Preethi","Priya","Radha","Ramya","Revathi","Riya",
        "Sakthi","Sangeetha","Saraswathi","Saranya","Selvi","Shalini","Shobha","Sneha","Suganya","Sumathi",
        "Swetha","Tamilselvi","Thenmozhi","Uma","Vanitha","Varalakshmi","Vidya","Yamuna","Yoga","Bharathi",
        "Charumathi","Dhanalakshmi","Elakiya","Gowri","Ilakkiya","Jayasree","Kanimozhi","Latha","Meenal","Nandhini",
        "Padma","Radhika","Sathya","Tara","Usha","Vaishnavi","Yamini","Aishwarya","Buvana","Chithra",
        "Devi","Ezhilarasi","Gomathi","Hemalatha","Iswarya","Jothika","Kirthana","Lakshmi","Mythili","Niranjana"
    };

    private static final String[] LAST_NAMES = {
        "Kumar","Raj","Devi","Raja","Krishnan","Murugan","Sundaram","Narayanan","Pandiyan","Subramanian",
        "Venkatesh","Raman","Pillai","Nair","Shanmugam","Selvan","Pandian","Gopal","Iyer","Bose",
        "Reddy","Sharma","Singh","Patel","Verma","Varma","Swamy","Das","Gupta","Mehta",
        "Rao","Chand","Babu","Nath","Prasad","Chandra","Mani","Vel","Nathan","Muthu",
        "Kannan","Arasu","Chelvan","Moorthy","Thevar","Ganesan","Rangan","Velu","Sekar","Iyengar"
    };

    // ── Academic Data ───────────────────────────────────────────────
    private static final String[] DEPARTMENTS = {
        "Computer Science","Information Technology","AI & Data Science","Cyber Security",
        "Mechanical Engineering","Civil Engineering","Electronics & Comm.","Electrical & Electronics",
        "Physics","Chemistry","Mathematics","English","Tamil","Commerce","Business Admin"
    };

    private static final String[][] COURSES_BY_DEPT = {
        {"B.Tech","B.E.","MCA"},       // Computer Science
        {"B.Tech","B.E.","MCA"},       // Information Technology
        {"B.Tech","B.E."},             // AI & Data Science
        {"B.Tech","B.E."},             // Cyber Security
        {"B.E.","M.E."},              // Mechanical Engineering
        {"B.E.","M.E."},              // Civil Engineering
        {"B.E.","B.Tech"},             // Electronics & Comm.
        {"B.E.","B.Tech"},             // Electrical & Electronics
        {"B.Sc.","M.Sc."},            // Physics
        {"B.Sc.","M.Sc."},            // Chemistry
        {"B.Sc.","M.Sc."},            // Mathematics
        {"B.A.","M.A."},              // English
        {"B.A.","M.A."},              // Tamil
        {"B.Com","M.Com"},             // Commerce
        {"MBA","B.Com"}                // Business Admin
    };

    private static final String[] YEARS = {"I Year","II Year","III Year","IV Year"};
    private static final String[] SECTIONS = {"A","B","C","D"};
    private static final String[] BLOOD_GROUPS = {"A+","A-","B+","B-","O+","O-","AB+","AB-"};
    private static final String[] GENDERS = {"Male","Female"};

    private static final String[] CITIES = {
        "Chennai","Coimbatore","Madurai","Trichy","Salem","Erode","Tiruppur","Vellore",
        "Thoothukudi","Nagercoil","Thanjavur","Dindigul","Karur","Theni","Namakkal",
        "Cuddalore","Kanchipuram","Hosur","Pollachi","Ooty","Tirunelveli","Kumbakonam",
        "Villupuram","Perambalur","Sivakasi","Ramanathapuram","Virudhunagar","Ariyalur",
        "Krishnagiri","Dharmapuri","Pudukkottai","Nagapattinam","Tiruvarur","Mayiladuthurai"
    };

    // ── Helper Methods ──────────────────────────────────────────────
    private static String pick(String[] arr) { return arr[random.nextInt(arr.length)]; }

    /**
     * Generates N student records and appends them to students.txt.
     * @param count Number of records to generate
     * @param startId Starting ID number (e.g. 701 → STU240701)
     */
    public static int generate(int count, int startId) {
        File file = new File("students.txt");
        int generated = 0;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            for (int i = startId; i < startId + count; i++) {
                String gender = pick(GENDERS);
                String first = gender.equals("Male") ? pick(MALE_NAMES) : pick(FEMALE_NAMES);
                String last = pick(LAST_NAMES);
                String name = first + " " + last;

                String sid = String.format("STU24%04d", i);
                String reg = String.format("24REG%04d", i);

                int deptIdx = random.nextInt(DEPARTMENTS.length);
                String dept = DEPARTMENTS[deptIdx];
                String course = COURSES_BY_DEPT[deptIdx][random.nextInt(COURSES_BY_DEPT[deptIdx].length)];

                String year = pick(YEARS);
                String section = pick(SECTIONS);
                String email = first.toLowerCase() + "." + i + "@kgcas.com";
                String phone = "98" + (10000000 + random.nextInt(90000000));
                String blood = pick(BLOOD_GROUPS);

                int day = 1 + random.nextInt(28);
                int month = 1 + random.nextInt(12);
                int byear = 2001 + random.nextInt(6);
                String dob = String.format("%02d/%02d/%04d", day, month, byear);

                String city = pick(CITIES);

                String record = String.join("|",
                    sid, name, reg, dept, year, section, email, phone, blood, dob, city, gender, course);

                bw.write(record);
                bw.newLine();
                generated++;
            }
        } catch (IOException ex) {
            System.err.println("Error writing to students.txt: " + ex.getMessage());
        }

        return generated;
    }

    /**
     * Standalone entry point – run this class directly to generate data.
     * Usage: java com.studentid.util.StudentDataGenerator [count] [startId]
     */
    public static void main(String[] args) {
        int count = 500;
        int startId = 701;

        if (args.length >= 1) count   = Integer.parseInt(args[0]);
        if (args.length >= 2) startId = Integer.parseInt(args[1]);

        System.out.println("═══════════════════════════════════════");
        System.out.println("  Student Data Generator");
        System.out.println("═══════════════════════════════════════");
        System.out.println("  Generating " + count + " records...");

        int result = generate(count, startId);

        System.out.println("  ✅ Successfully added " + result + " student records.");
        System.out.println("  📁 File: students.txt");
        System.out.println("═══════════════════════════════════════");
    }
}
