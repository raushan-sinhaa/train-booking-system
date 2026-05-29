package ticket.booking;


import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.service.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class app {

    public static void main(String[] args) {

        System.out.println("===== TRAIN BOOKING SYSTEM =====");

        Scanner scanner = new Scanner(System.in);

        int option = 0;

        // FIXED: moved outside loop
        Train trainSelectedForBooking = null;

        UserBookingService userBookingService;

        try {
            userBookingService = new UserBookingService();
        }
        catch (IOException ex) {
            ex.printStackTrace();
            return;
        }

        while (option != 7) {

            System.out.println("\nChoose Option");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit");

            System.out.print("Enter choice: ");

            option = scanner.nextInt();

            switch (option) {

                case 1:

                    System.out.println("Enter username:");
                    String signupName = scanner.next();

                    System.out.println("Enter password:");
                    String signupPassword = scanner.next();

                    User signupUser = new User(
                            signupName,
                            signupPassword,
                            UserServiceUtil.hashPassword(signupPassword),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );

                    Boolean signupSuccess =
                            userBookingService.signUp(signupUser);

                    if (signupSuccess) {
                        System.out.println("Signup Successful");
                    } else {
                        System.out.println("Signup Failed");
                    }

                    break;

                case 2:

                    System.out.println("Enter username:");
                    String loginName = scanner.next();

                    System.out.println("Enter password:");
                    String loginPassword = scanner.next();

                    User loginUser = new User(
                            loginName,
                            loginPassword,
                            UserServiceUtil.hashPassword(loginPassword),
                            new ArrayList<>(),
                            UUID.randomUUID().toString()
                    );

                    try {

                        userBookingService =
                                new UserBookingService(loginUser);

                        Boolean loggedIn =
                                userBookingService.loginUser();

                        if (loggedIn) {
                            System.out.println("Login Successful");
                        } else {
                            System.out.println("Invalid Credentials");
                        }

                    }
                    catch (IOException ex) {
                        ex.printStackTrace();
                    }

                    break;

                case 3:

                    System.out.println("Fetching your bookings...");
                    userBookingService.fetchBookings();

                    break;

                case 4:

                    System.out.println("Enter source station:");
                    String source = scanner.next();

                    System.out.println("Enter destination station:");
                    String destination = scanner.next();

                    List<Train> trains =
                            userBookingService.getTrains(source, destination);

                    if (trains.isEmpty()) {
                        System.out.println("No trains found");
                        break;
                    }

                    int index = 1;

                    for (Train train : trains) {

                        System.out.println(
                                index + ". Train ID : "
                                        + train.getTrainId()
                        );

                        for (Map.Entry<String, String> entry :
                                train.getStationTimes().entrySet()) {

                            System.out.println(
                                    "Station : " + entry.getKey()
                                            + " Time : "
                                            + entry.getValue()
                            );
                        }

                        index++;
                    }

                    System.out.println(
                            "Select train by typing 1,2,3..."
                    );

                    int selectedTrain = scanner.nextInt();

                    // FIXED
                    trainSelectedForBooking =
                            trains.get(selectedTrain - 1);

                    System.out.println("Train Selected");

                    break;

                case 5:

                    if (trainSelectedForBooking == null) {
                        System.out.println(
                                "Please search and select train first"
                        );
                        break;
                    }

                    System.out.println("Available seats:");

                    List<List<Integer>> seats =
                            userBookingService.fetchSeats(
                                    trainSelectedForBooking
                            );

                    for (List<Integer> row : seats) {

                        for (Integer seat : row) {
                            System.out.print(seat + " ");
                        }

                        System.out.println();
                    }

                    System.out.println("Enter row:");
                    int row = scanner.nextInt();

                    System.out.println("Enter column:");
                    int col = scanner.nextInt();

                    Boolean booked =
                            userBookingService.bookTrainSeat(
                                    trainSelectedForBooking,
                                    row,
                                    col
                            );

                    if (booked) {
                        System.out.println(
                                "Seat booked successfully!"
                        );
                    } else {
                        System.out.println(
                                "Seat booking failed"
                        );
                    }

                    break;

                case 6:

                    System.out.println(
                            "Enter ticket id to cancel:"
                    );

                    String ticketId = scanner.next();

                    Boolean cancelled =
                            userBookingService.cancelBooking(ticketId);

                    if (cancelled) {
                        System.out.println("Booking Cancelled");
                    } else {
                        System.out.println("Cancellation Failed");
                    }

                    break;

                case 7:

                    System.out.println(
                            "Thank you for using Train Booking System"
                    );

                    break;

                default:

                    System.out.println("Invalid Option");
            }
        }

        scanner.close();
    }
}