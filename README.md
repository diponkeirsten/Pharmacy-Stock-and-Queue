# Pharmacy-Stock-and-Queue
The Pharmacy Stock & Queue Application is a desktop Java application built for a Rural Health Unit (RHU) to support the distribution of free medicines. The system allows Admin to manage staff accounts, Staff to oversee medicine inventory, reports, appointments, and walk-in customers, while Customers can view available medicines and create pick-appointments. 

Group Members and Class Contributions

Group Member	               Role	                   Classes Developed
Nicole Villanueva	      Project Manager	       FileStorage, Report, Report rules
Keirsten Dipon	        Lead Developer	       WalkInQueue, Medicine
Lenlen Casyao	          Frontend Developer     Staff, Customer, User, Customer Types
Jay Mark Gabito	        UI/UX Designer	       Appointment, AppointmentScheduler
Kath Mariela Borabo	    Documentation	         Inventory
Bernadette Españo 	    QA/Tester	             Admin

How to Run the Program

1. Open the project folder (the one containing src). Click the address bar, type cmd, and press Enter.
2. Compile the code:
   javac -d out src\backend\*.java
   src\frontend\*.java src\tests\*.java
4. Start the web system:
   java -cp out frontend.WebServer
5. Open http://localhost:8080 in a browser.
6. To close the system, press Ctrl + C in the terminal.

Programming Language

• Backend: Java
• Web interface: HTML, CSS, JavaScript
