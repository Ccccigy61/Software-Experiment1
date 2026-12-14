package net.mooctest;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

public class GeneratedHotelTest {
    
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    
    @Before
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }
    
    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }
    
    @Test
    public void testRoomConstructorValid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals(101, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.001);
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomConstructorInvalidRoomCode() {
        new Room(100, "Standard Room", 2, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomConstructorInvalidRoomCodeWithZero() {
        new Room(200, "Standard Room", 2, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomConstructorInvalidType() {
        new Room(101, "Invalid Type", 2, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomConstructorInvalidCapacity() {
        new Room(101, "Standard Room", 0, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomConstructorInvalidPrice() {
        new Room(101, "Standard Room", 2, -100.0);
    }
    
    @Test
    public void testRoomStateTransitions() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        
        // Free -> Booked
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        
        // Booked -> CheckIn
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
        
        // CheckIn -> Free
        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test
    public void testRoomStateTransitionsWithUnsubscribe() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        
        // Free -> Booked
        room.book();
        assertTrue(room.getState() instanceof BookedState);
        
        // Booked -> Free
        room.unsubscribe();
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateInvalidBook() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateInvalidCheckOut() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkOut();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateInvalidBook() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkIn();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateInvalidUnsubscribe() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkIn();
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateInvalidCheckIn() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkIn();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeTimeStateInvalidUnsubscribe() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeTimeStateInvalidCheckOut() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkOut();
    }
    
    @Test
    public void testRoomTypeValidation() {
        assertTrue(RoomType.isRoomType("Standard Room"));
        assertTrue(RoomType.isRoomType("Advanced Room"));
        assertTrue(RoomType.isRoomType("Deluxe Room"));
        assertFalse(RoomType.isRoomType("Invalid Room"));
        assertFalse(RoomType.isRoomType(null));
    }
    
    @Test
    public void testHotelAddRoom() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(101, Hotel.rooms.get(0).getRoomCode());
        assertEquals(120.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testHotelAddRoomAdvanced() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Advanced Room", 101, 2);
        assertEquals(180.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testHotelAddRoomDeluxe() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Deluxe Room", 101, 2);
        assertEquals(240.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testHotelAddRoomDuplicate() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Standard Room", 101, 3);
    }
    
    @Test
    public void testHotelQueryRoom() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.queryRoom(101);
        assertTrue(outContent.toString().contains("RoomCode: 101"));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testHotelQueryRoomNotExist() {
        Hotel hotel = new Hotel();
        Hotel.queryRoom(999);
    }
    
    @Test
    public void testHotelRemoveRoom() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.removeRoomFromList(101);
        assertEquals(0, Hotel.rooms.size());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testHotelRemoveRoomNotExist() {
        Hotel hotel = new Hotel();
        Hotel.removeRoomFromList(999);
    }
    
    @Test
    public void testHotelGetFreeRooms() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 3);
        Hotel.addRoom("Deluxe Room", 103, 4);
        
        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(3, freeRooms.size());
        
        // Book one room
        Hotel.rooms.get(0).book();
        freeRooms = Hotel.getFreeRooms();
        assertEquals(2, freeRooms.size());
    }
    
    @Test
    public void testManagerCheckIn() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        
        double price = manager.checkIn(3, 101);
        assertEquals(360.0, price, 0.001);
        assertTrue(Hotel.rooms.get(0).getState() instanceof CheckInState);
    }
    
    @Test
    public void testManagerCheckInDiscount() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        
        double price = manager.checkIn(5, 101);
        assertEquals(540.0, price, 0.001);
    }
    
    @Test
    public void testManagerCheckInLongStay() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        
        double price = manager.checkIn(10, 101);
        assertEquals(960.0, price, 0.001);
    }
    
    @Test(expected = NullPointerException.class)
    public void testManagerCheckInRoomNotExist() {
        Hotel hotel = new Hotel();
        Manager manager = new Manager();
        manager.checkIn(3, 999);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testManagerCheckInInvalidDays() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        manager.checkIn(0, 101);
    }
    
    @Test
    public void testManagerTransferPrice() {
        Manager manager = new Manager();
        assertEquals("I", manager.transferPrice(1));
        assertEquals("IV", manager.transferPrice(4));
        assertEquals("V", manager.transferPrice(5));
        assertEquals("IX", manager.transferPrice(9));
        assertEquals("X", manager.transferPrice(10));
        assertEquals("XL", manager.transferPrice(40));
        assertEquals("L", manager.transferPrice(50));
        assertEquals("XC", manager.transferPrice(90));
        assertEquals("C", manager.transferPrice(100));
        assertEquals("CD", manager.transferPrice(400));
        assertEquals("D", manager.transferPrice(500));
        assertEquals("CM", manager.transferPrice(900));
        assertEquals("M", manager.transferPrice(1000));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999));
    }
    
    @Test
    public void testManagerTransferPriceInvalid() {
        Manager manager = new Manager();
        assertNull(manager.transferPrice(-1));
        assertNull(manager.transferPrice(4000));
    }
    
    @Test
    public void testRoomToString() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        String expected = "RoomCode: 101" + System.getProperty("line.separator")
                + "RoomType: Standard Room" + System.getProperty("line.separator")
                + "Capacity: 2" + System.getProperty("line.separator")
                + "RoomState: Free" + System.getProperty("line.separator")
                + "Price: 100.0" + System.getProperty("line.separator");
        assertEquals(expected, room.toString());
    }
    
    @Test
    public void testHotelPrintAllRoomsInfo() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 3);
        Hotel.addRoom("Deluxe Room", 103, 4);
        
        Hotel.printAllRoomsInfo();
        String output = outContent.toString();
        assertTrue(output.contains("RoomCode: 101"));
        assertTrue(output.contains("RoomCode: 102"));
        assertTrue(output.contains("RoomCode: 103"));
    }
    
    @Test
    public void testRoomPriceValidation() {
        Room room = new Room();
        room.setPrice(100.0);
        assertEquals(100.0, room.getPrice(), 0.001);
        
        room.setPrice(100.5);
        assertEquals(100.5, room.getPrice(), 0.001);
        
        room.setPrice(100.55);
        assertEquals(100.55, room.getPrice(), 0.001);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomPriceValidationTooManyDecimals() {
        Room room = new Room();
        room.setPrice(100.555);
    }
    
    @Test
    public void testRoomCapacityValidation() {
        Room room = new Room();
        room.setCapacity(1);
        assertEquals(1, room.getCapacity());
        
        room.setCapacity(10);
        assertEquals(10, room.getCapacity());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCapacityValidationTooLow() {
        Room room = new Room();
        room.setCapacity(0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCapacityValidationTooHigh() {
        Room room = new Room();
        room.setCapacity(11);
    }
    
    @Test
    public void testRoomCodeValidation() {
        Room room = new Room();
        room.setRoomCode(101);
        assertEquals(101, room.getRoomCode());
        
        room.setRoomCode(999);
        assertEquals(999, room.getRoomCode());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCodeValidationTooLow() {
        Room room = new Room();
        room.setRoomCode(100);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCodeValidationTooHigh() {
        Room room = new Room();
        room.setRoomCode(1000);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCodeValidationContainsZero() {
        Room room = new Room();
        room.setRoomCode(200);
    }
}