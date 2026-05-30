import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.io.*;

class User {
  private String role;

  public User(String role) {
    this.role = role;
  }

  public String getRole() {
    return this.role;
  }
}

class Event {
  private int eventId;
  private String eventName;
  private String eventDate;
  private String eventTime;
  private String location;
  private int maxParticipants;

  private ArrayList<String> registeredParticipants;
  private ArrayList<String> waitlist;

  public Event(int eventId, String eventName, String eventDate, String eventTime, String location, int maxParticipants) {
    this.eventId = eventId;
    this.eventName = eventName;
    this.eventDate = eventDate;
    this.eventTime = eventTime;
    this.location = location;
    this.maxParticipants = maxParticipants;
    this.registeredParticipants = new ArrayList<>();
    this.waitlist = new ArrayList<>();
  }

  public int getEventId() { return eventId; }
  public String getEventName() { return eventName; }
  public void setEventName(String eventName) { this.eventName = eventName; }
  public String getEventDate() { return eventDate; }
  public String getEventTime() { return eventTime; }
  public void setEventTime(String eventTime) { this.eventTime = eventTime; }
  public String getLocation() { return location; }
  public void setLocation(String location) { this.location = location; }
  public int getRegisteredCount() { return registeredParticipants.size(); }
  public int getWaitlistCount() { return waitlist.size(); }
  public int getMaxParticipants() { return maxParticipants; }

  public ArrayList<String> getRegisteredParticipants() { return registeredParticipants; }
  public ArrayList<String> getWaitlist() { return waitlist; }

  @Override
  public String toString() {
    return "ID: " + eventId + " | Name: " + eventName + " | Date: " + eventDate +
            " | Time: " + eventTime + " | Location: " + location +
            " | Registered: " + getRegisteredCount() + "/" + maxParticipants +
            " | Waitlist: " + getWaitlistCount();
  }
}

class EventSystem {
  private ArrayList<Event> eventsList = new ArrayList<>();
  private Scanner input = new Scanner(System.in);

  private final String EVENTS_FILE = "events.txt";
  private final String REG_FILE = "registrations.txt";
  private final String WAIT_FILE = "waitlists.txt";

  public EventSystem() {

    loadDataFromFile();
  }

  private Event findEventById(int id) {
    for (Event e : eventsList) {
      if (e.getEventId() == id) {
        return e;
      }
    }
    return null;
  }

  private boolean isValidDate(String date) {

    return date.matches("\\d{2}/\\d{2}/\\d{4}");
  }

  private boolean isValidTime(String time) {

    return time.matches("\\d{2}:\\d{2}");
  }

  public void createEvent() {
    System.out.println("\n--- Create New Event ---");

    int id = 0;
    try {
      System.out.print("Enter Unique Event ID (Integer): ");
      id = input.nextInt();
      input.nextLine();
    } catch (Exception e) {
      System.out.println("Invalid input type. Event ID must be an integer.");
      input.nextLine();
      return;
    }

    if (findEventById(id) != null) {
      System.out.println("Duplicate Event ID. An event with this ID already exists");
      return;
    }

    System.out.print("Enter Event Name: ");
    String name = input.nextLine().trim();
    if (name.isEmpty()) {
      System.out.println("Validation Failed: Event Name cannot be empty.");
      return;
    }

    System.out.print("Enter Event Date (dd/mm/yyyy): ");
    String date = input.nextLine().trim();
    if (!isValidDate(date)) {
      System.out.println("Validation Failed: Incorrect date format. Must be dd/mm/yyyy.");
      return;
    }

    System.out.print("Enter Event Time (HH:mm): ");
    String time = input.nextLine().trim();
    if (!isValidTime(time)) {
      System.out.println("Validation Failed: Incorrect time format. Must be HH:mm.");
      return;
    }

    System.out.print("Enter Location: ");
    String location = input.nextLine().trim();
    if (location.isEmpty()) {
      System.out.println("Validation Failed: Location cannot be empty.");
      return;
    }

    int max = 0;
    try {
      System.out.print("Enter Maximum Participants: ");
      max = input.nextInt();
      if (max <= 0) {
        System.out.println("Validation Failed: Maximum participants must be a positive integer.");
        return;
      }
    } catch (Exception e) {
      System.out.println("Invalid input type. Maximum participants must be a number.");
      input.nextLine();
      return;
    }

    Event newEvent = new Event(id, name, date, time, location, max);
    eventsList.add(newEvent);
    System.out.println("Event successfully created.");
  }

  public void updateEventDetails() {
    System.out.println("\n--- Update Event Details ---");
    System.out.print("Enter Event ID to update: ");

    int id;
    try {
      id = input.nextInt();
      input.nextLine();
    } catch (Exception e) {
      System.out.println("Invalid input type.");
      input.nextLine();
      return;
    }

    Event event = findEventById(id);
    if (event == null) {
      System.out.println("Non-existent event. Event not found.");
      return;
    }

    System.out.println("What details would you like to update?");
    System.out.println("1. Event Name");
    System.out.println("2. Event Time");
    System.out.println("3. Location");
    System.out.print("Choose option (1-3): ");
    int choice = input.nextInt();
    input.nextLine();

    switch (choice) {
      case 1:
        System.out.print("Enter new Event Name: ");
        String newName = input.nextLine().trim();
        if (newName.isEmpty()) {
          System.out.println("Validation Failed: Name cannot be empty.");
        } else {
          event.setEventName(newName);
          System.out.println("Event details updated.");
        }
        break;
      case 2:
        System.out.print("Enter new Event Time (HH:mm): ");
        String newTime = input.nextLine().trim();
        if (!isValidTime(newTime)) {
          System.out.println("Validation Failed: Incorrect format.");
        } else {
          event.setEventTime(newTime);
          System.out.println("Event details updated.");
        }
        break;
      case 3:
        System.out.print("Enter new Location: ");
        String newLoc = input.nextLine().trim();
        if (newLoc.isEmpty()) {
          System.out.println("Validation Failed: Location cannot be empty.");
        } else {
          event.setLocation(newLoc);
          System.out.println("Event details updated.");
        }
        break;
      default:
        System.out.println("Invalid choice. No updates made.");
    }
  }

  public void cancelEvent() {
    System.out.println("\n--- Cancel Event ---");
    System.out.print("Enter Event ID to cancel: ");
    try {
      int id = input.nextInt();
      Event event = findEventById(id);
      if (event == null) {
        System.out.println("Non-existent event. Event not found.");
        return;
      }
      eventsList.remove(event);
      System.out.println("Event successfully canceled.");
    } catch (Exception e) {
      System.out.println("Invalid input type.");
      input.nextLine();
    }
  }

  public void viewParticipantsAndWaitlists() {
    if (eventsList.isEmpty()) {
      System.out.println("No events available to display.");
      return;
    }

    System.out.println("\n--- Sort Options ---");
    System.out.println("1. Sort by Event Name");
    System.out.println("2. Sort by Event Date");
    System.out.print("Choose sorting option (1 or 2): ");
    int choice = input.nextInt();

    if (choice == 1) {
      Collections.sort(eventsList, new Comparator<Event>() {
        @Override
        public int compare(Event e1, Event e2) {
          return e1.getEventName().compareToIgnoreCase(e2.getEventName());
        }
      });
    } else if (choice == 2) {
      Collections.sort(eventsList, new Comparator<Event>() {
        @Override
        public int compare(Event e1, Event e2) {
          return e1.getEventDate().compareTo(e2.getEventDate());
        }
      });
    }

    System.out.println("\nShowing all events:");
    for (Event e : eventsList) {
      System.out.println(e.toString());
      System.out.println("   Registered: " + e.getRegisteredParticipants());
      System.out.println("   Waitlist: " + e.getWaitlist());
    }
  }

  public void searchEvents() {
    System.out.println("\n--- Search Events ---");
    System.out.println("1. Search by Event Name (Full/Partial)");
    System.out.println("2. Search by Event Date");
    System.out.print("Choose option (1-2): ");
    int choice = input.nextInt();
    input.nextLine(); // Clear buffer

    boolean dynamicFound = false;

    if (choice == 1) {
      System.out.print("Enter full or partial event name: ");
      String queryName = input.nextLine().toLowerCase();
      System.out.println("\n--- Search Results ---");
      for (Event e : eventsList) {
        if (e.getEventName().toLowerCase().contains(queryName)) {
          System.out.println(e.toString());
          dynamicFound = true;
        }
      }
    } else if (choice == 2) {
      System.out.print("Enter event date (dd/mm/yyyy): ");
      String queryDate = input.nextLine();
      System.out.println("\n--- Search Results ---");
      for (Event e : eventsList) {
        if (e.getEventDate().equals(queryDate)) {
          System.out.println(e.toString());
          dynamicFound = true;
        }
      }
    } else {
      System.out.println("Invalid search criterion context option.");
      return;
    }

    if (!dynamicFound) {
      System.out.println("No records matched your query terms.");
    }
  }

  public void viewAvailableEvents() {
    if (eventsList.isEmpty()) {
      System.out.println("No available events.");
    } else {
      System.out.println("\nShowing list of currently available public events...");
      for (Event e : eventsList) {
        System.out.println(e.toString());
      }
    }
  }

  public void registerForEvent() {
    System.out.println("\n--- Register for Event ---");
    System.out.print("Enter your Student ID: ");
    String studentId = input.next().trim();
    System.out.print("Enter Event ID to register: ");

    try {
      int id = input.nextInt();
      Event event = findEventById(id);
      if (event == null) {
        System.out.println("Non-existent event.");
        return;
      }

      if (event.getRegisteredParticipants().contains(studentId) || event.getWaitlist().contains(studentId)) {
        System.out.println("Duplicate Registration: You are already signed up or waitlisted for this event.");
        return;
      }

      if (event.getRegisteredCount() < event.getMaxParticipants()) {
        event.getRegisteredParticipants().add(studentId);
        System.out.println("Space available. Successfully registered for the event.");
      } else {
        event.getWaitlist().add(studentId);
        System.out.println("Event is full. Placed automatically on the waitlist.");
      }
    } catch (Exception e) {
      System.out.println("Invalid input data formats handled gracefully.");
      input.nextLine();
    }
  }

  public void cancelRegistration() {
    System.out.println("\n--- Cancel Registration or Waitlist Entry ---");
    System.out.print("Enter your Student ID: ");
    String studentId = input.next().trim();
    System.out.print("Enter Event ID to cancel registration: ");

    try {
      int id = input.nextInt();
      Event event = findEventById(id);
      if (event == null) {
        System.out.println("Non-existent event.");
        return;
      }

      if (event.getRegisteredParticipants().contains(studentId)) {
        event.getRegisteredParticipants().remove(studentId);
        System.out.println("Event registration successfully canceled.");

        if (!event.getWaitlist().isEmpty()) {
          Thread promotionThread = new Thread(new Runnable() {
            @Override
            public void run() {
              try {
                Thread.sleep(500);
                String nextStudent = event.getWaitlist().remove(0);
                event.getRegisteredParticipants().add(nextStudent);
                System.out.println("\nRegistration cancelled. Student "
                        + nextStudent + " has been promoted from the waitlist to the event.");
              } catch (InterruptedException e) {
                System.out.println("Background processing thread ran into structural bugs.");
              }
            }
          });
          promotionThread.start();
        }
      } else if (event.getWaitlist().contains(studentId)) {
        event.getWaitlist().remove(studentId);
        System.out.println("Waitlist entry successfully canceled.");
      } else {
        System.out.println("Registration records context lookup missing matching key constraints.");
      }
    } catch (Exception e) {
      System.out.println("Problem structural parsing of raw string primitives types context.");
      input.nextLine();
    }
  }

  public void viewRegistrationStatus() {
    System.out.println("\n--- Check Registration Status ---");
    System.out.print("Enter your Student ID: ");
    String studentId = input.next().trim();

    boolean found = false;
    for (Event e : eventsList) {
      if (e.getRegisteredParticipants().contains(studentId)) {
        System.out.println("Event: " + e.getEventName() + " | Status: REGISTERED");
        found = true;
      } else if (e.getWaitlist().contains(studentId)) {
        int position = e.getWaitlist().indexOf(studentId) + 1;
        System.out.println("Event: " + e.getEventName() + " | Status: WAITLISTED (Position: " + position + ")");
        found = true;
      }
    }
    if (!found) {
      System.out.println("You have no active registrations or waitlist entries.");
    }
  }

  public void saveDataToFile() {
    try {
      PrintWriter outEvents = new PrintWriter(new FileWriter(EVENTS_FILE));
      PrintWriter outReg = new PrintWriter(new FileWriter(REG_FILE));
      PrintWriter outWait = new PrintWriter(new FileWriter(WAIT_FILE));

      for (Event e : eventsList) {
        outEvents.println(e.getEventId() + "," + e.getEventName() + "," + e.getEventDate() + "," +
                e.getEventTime() + "," + e.getLocation() + "," + e.getMaxParticipants());

        for (String sId : e.getRegisteredParticipants()) {
          outReg.println(e.getEventId() + "," + sId);
        }

        for (String sId : e.getWaitlist()) {
          outWait.println(e.getEventId() + "," + sId);
        }
      }

      outEvents.close();
      outReg.close();
      outWait.close();
      System.out.println("Program persistence records securely written state collections updates.");
    } catch (IOException e) {
      System.out.println("File persistence system pipeline broken: " + e.getMessage());
    }
  }

  private void loadDataFromFile() {
    File f1 = new File(EVENTS_FILE);
    if (!f1.exists()) return;

    try {
      BufferedReader brEvents = new BufferedReader(new FileReader(EVENTS_FILE));
      String line;
      while ((line = brEvents.readLine()) != null) {
        String[] tokens = line.split(",");
        int id = Integer.parseInt(tokens[0]);
        String name = tokens[1];
        String date = tokens[2];
        String time = tokens[3];
        String location = tokens[4];
        int max = Integer.parseInt(tokens[5]);
        eventsList.add(new Event(id, name, date, time, location, max));
      }
      brEvents.close();

      File f2 = new File(REG_FILE);
      if (f2.exists()) {
        BufferedReader brReg = new BufferedReader(new FileReader(REG_FILE));
        while ((line = brReg.readLine()) != null) {
          String[] tokens = line.split(",");
          int eId = Integer.parseInt(tokens[0]);
          String sId = tokens[1];
          Event match = findEventById(eId);
          if (match != null) match.getRegisteredParticipants().add(sId);
        }
        brReg.close();
      }

      File f3 = new File(WAIT_FILE);
      if (f3.exists()) {
        BufferedReader brWait = new BufferedReader(new FileReader(WAIT_FILE));
        while ((line = brWait.readLine()) != null) {
          String[] tokens = line.split(",");
          int eId = Integer.parseInt(tokens[0]);
          String sId = tokens[1];
          Event match = findEventById(eId);
          if (match != null) match.getWaitlist().add(sId);
        }
        brWait.close();
      }
    } catch (Exception e) {
      System.out.println("Data load runtime corruption checks triggered parsing system defaults.");
    }
  }
}

public class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);

    System.out.println("====== SYSTEM STARTUP ======");
    System.out.println("Select your system entry role:");
    System.out.println("1. Staff User");
    System.out.println("2. Student User");
    System.out.print("Enter choice (1 or 2): ");

    int roleChoice = 0;
    try {
      roleChoice = scanner.nextInt();
    } catch (Exception e) {
      System.out.println("Invalid structural flag sequence typed. Exiting application.");
      scanner.close();
      return;
    }

    String chosenRole = "";
    if (roleChoice == 1) {
      chosenRole = "Staff";
    } else if (roleChoice == 2) {
      chosenRole = "Student";
    } else {
      System.out.println("Invalid execution flag. Exiting application.");
      scanner.close();
      return;
    }

    User currentUser = new User(chosenRole);
    EventSystem systemManager = new EventSystem();

    System.out.println("\nAuthenticated successfully as: " + currentUser.getRole());

    boolean exitProgram = false;
    do {
      System.out.println("\n--- MAIN MENU (" + currentUser.getRole() + " View) ---");

      if (currentUser.getRole().equals("Staff")) {
        System.out.println("1. Create Event");
        System.out.println("2. Update Event Details");
        System.out.println("3. Cancel Event");
        System.out.println("4. View Registered Participants and Waitlists");
        System.out.println("5. Search Events Options");
        System.out.println("6. Save & Exit Program Workspace");
        System.out.print("Choose option (1-6): ");

        int choice = 0;
        try {
          choice = scanner.nextInt();
        } catch (Exception e) {
          System.out.println("Invalid format type input scanner error reset processing.");
          scanner.nextLine();
          continue;
        }

        switch (choice) {
          case 1: systemManager.createEvent(); break;
          case 2: systemManager.updateEventDetails(); break;
          case 3: systemManager.cancelEvent(); break;
          case 4: systemManager.viewParticipantsAndWaitlists(); break;
          case 5: systemManager.searchEvents(); break;
          case 6:
            systemManager.saveDataToFile();
            exitProgram = true;
            break;
          default: System.out.println("Invalid action code.");
        }
      }
      else if (currentUser.getRole().equals("Student")) {
        System.out.println("1. View Available Events");
        System.out.println("2. Register for Events");
        System.out.println("3. Cancel Event Registration");
        System.out.println("4. View Your Registration Status");
        System.out.println("5. Search Events Options");
        System.out.println("6. Save & Exit Program Workspace");
        System.out.print("Choose option (1-6): ");

        int choice = 0;
        try {
          choice = scanner.nextInt();
        } catch (Exception e) {
          System.out.println("Invalid format type input scanner error reset processing.");
          scanner.nextLine();
          continue;
        }

        switch (choice) {
          case 1: systemManager.viewAvailableEvents(); break;
          case 2: systemManager.registerForEvent(); break;
          case 3: systemManager.cancelRegistration(); break;
          case 4: systemManager.viewRegistrationStatus(); break;
          case 5: systemManager.searchEvents(); break;
          case 6:
            systemManager.saveDataToFile();
            exitProgram = true;
            break;
          default: System.out.println("Invalid action code.");
        }
      }

    } while (!exitProgram);

    System.out.println("Application shutdown. Goodbye!");
    scanner.close();
  }
}