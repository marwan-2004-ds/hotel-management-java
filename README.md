# Hotel Management System (Java Swing)

Desktop application for managing a hotel, with five tabs:

| Tab | Features |
|---|---|
| Customers | Add, update and delete guests with check-in and check-out dates |
| Employees | Staff contact details, position and department |
| Rooms | Room number, type and price |
| Services | Hotel services with description and price |
| Reservations | Manage bookings and save them to `reservation.txt` |

Numeric fields are validated. Data is kept in memory while the application is open;
only reservations can be saved to a file.

![Screenshot](screenshot.png)

## Run
```
javac -encoding utf-8 FullHotelGUI.java
java FullHotelGUI
```
