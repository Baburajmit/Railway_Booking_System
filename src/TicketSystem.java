import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TicketSystem {
    private final List<String> availableBerth = new ArrayList<>();
    private final Queue<Passenger> RACQueue=new LinkedList<>();
    private final Queue<Passenger> waitingListQueue=new LinkedList<>();
    private final List<Passenger> confirmedPassenger=new LinkedList<>();
    //generate unique Ticket ID
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final int MAX_COUNTER = Integer.MAX_VALUE;
    private final int TOTAL_CONFIRMED=63;
    private final int TOTAL_RAC=18;
    private final int TOTAL_WAITING=10;

    public TicketSystem(){
        int perType= TOTAL_CONFIRMED/3;
        for (int i=0;i<perType;i++){
            availableBerth.add("L");
            availableBerth.add("U");
            availableBerth.add("M");
        }
    }

    public void bookTicket(String name,int age,String gender,String berthPreference){
        String ticketId = generateID(name.toUpperCase());
        Passenger passenger;
        if (!availableBerth.isEmpty()){
            String allocatedBerth = allocatedBerth(age,gender,berthPreference);
            passenger = new Passenger(name,age,gender,berthPreference,allocatedBerth,ticketId);
            confirmedPassenger.add(passenger);
            availableBerth.remove(allocatedBerth);
            System.out.println("Ticket confirmed: "+passenger);
        }else if (RACQueue.size() < TOTAL_RAC){
            passenger=new Passenger(name,age,gender,berthPreference,"RAC",ticketId);
            RACQueue.offer(passenger);
            System.out.println("Ticket is RAC: "+passenger);
        }else if (waitingListQueue.size() < TOTAL_WAITING){
            passenger=new Passenger(name,age,gender,berthPreference,"Waiting List",ticketId);
            waitingListQueue.offer(passenger);
            System.out.println("Ticket in Waiting List: "+passenger);
        }else {
            System.out.println("No Tickets Available!");
        }
    }

    //generate unique Ticket ID method
    public static String generateID(String prefix) {
        long ts = System.currentTimeMillis(); // current time in ms
        int count = COUNTER.getAndIncrement(); // increases with each call
        // we do not need this line
        if (count > MAX_COUNTER) {
            COUNTER.set(0);
            count = COUNTER.getAndIncrement();
        }
        return String.format("%s-%d-%04d", prefix, ts, count);
    }

    private String allocatedBerth(int age, String gender, String berthPreference){
        if ((age>60) || (gender.equalsIgnoreCase("female") && availableBerth.contains("L"))){
            return "L";
        }
        if (availableBerth.contains(berthPreference)){
            return berthPreference;
        }
        return availableBerth.get(0);
    }

    public void cancelTicket(String ticketId){
        Optional<Passenger> passengerOpt=confirmedPassenger.stream()
                .filter(p -> p.ticketId.equals(ticketId))
                .findFirst();
        if (passengerOpt.isPresent()){
            Passenger passenger=passengerOpt.get();
            confirmedPassenger.remove(passenger);
            availableBerth.add(passenger.allocatedBerth);
            if (!RACQueue.isEmpty()){
                Passenger racpassenger=RACQueue.poll();
                String allocatedBerth=allocatedBerth(racpassenger.age, racpassenger.gender, racpassenger.berthPreference);
                racpassenger.allocatedBerth=allocatedBerth;
                confirmedPassenger.add(racpassenger);
                availableBerth.remove(allocatedBerth);
                System.out.println("RAC Ticket moved to confirmed: "+racpassenger);
            }
            if (!waitingListQueue.isEmpty()){
                Passenger waitingPassenger=waitingListQueue.poll();
                RACQueue.offer(waitingPassenger);
                waitingPassenger.allocatedBerth="RAC";
                System.out.println("Waiting list ticket moved to RAC: "+waitingPassenger);
            }
            System.out.println("Ticket cancelled successfully for ID: "+ticketId);
        }else {
            System.out.println("No ticket found with ID: "+ticketId);
        }
    }

    public void printBookedTicket(){
        if (confirmedPassenger.isEmpty()){
            System.out.println("No Confirmed tickets");
        }else {
            System.out.println("Confirmed Tickets: ");
            for (Passenger passenger:confirmedPassenger){
                System.out.println(passenger);
            }
        }
    }

    public void viewRacTickets(){
        if (RACQueue.isEmpty()){
            System.out.println("No RAC Tickets.");
        }else {
            System.out.println("RAC Tickets: ");
            for (Passenger passenger:RACQueue){
                System.out.println(passenger);
            }
        }
    }

    public void viewWaitingListTickets(){
        if (waitingListQueue.isEmpty()){
            System.out.println("No Waiting List Tickets.");
        }else {
            System.out.println("Waiting List Tickets: ");
            for (Passenger passenger:waitingListQueue){
                System.out.println(passenger);
            }
        }
    }

    public void printAvailableTickets(){
        System.out.println("Available Berths: "+ availableBerth.size());
        System.out.println("Available RAC Tickets: "+ (TOTAL_RAC-RACQueue.size()));
        System.out.println("Available Waiting List Tickets: " + (TOTAL_WAITING-waitingListQueue.size()));
    }
}
