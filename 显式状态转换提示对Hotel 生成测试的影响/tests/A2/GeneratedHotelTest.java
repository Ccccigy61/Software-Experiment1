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
        new Room(101, "Invalid Room", 2, 100.0);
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
        
        // Booked -> Free (unsubscribe)
        room.unsubscribe();
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeStateBookInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeStateCheckOutInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkOut();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateBookInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateCheckOutInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkOut();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateBookInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkIn();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateUnsubscribeInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkIn();
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateCheckInInvalid() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkIn();
        room.checkIn();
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
        Hotel.addRoom("Standard Room", 101, 2);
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
        Hotel.removeRoomFromList(101);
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
        Hotel.queryRoom(101);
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
    public void testManagerCheckInWithDiscount() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(5, 101);
        assertEquals(540.0, price, 0.001);
    }
    
    @Test
    public void testManagerCheckInWithLargeDiscount() {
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
        manager.checkIn(3, 101);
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
        assertEquals("I", manager.transferPrice(1.0));
        assertEquals("IV", manager.transferPrice(4.0));
        assertEquals("V", manager.transferPrice(5.0));
        assertEquals("IX", manager.transferPrice(9.0));
        assertEquals("X", manager.transferPrice(10.0));
        assertEquals("XL", manager.transferPrice(40.0));
        assertEquals("L", manager.transferPrice(50.0));
        assertEquals("XC", manager.transferPrice(90.0));
        assertEquals("C", manager.transferPrice(100.0));
        assertEquals("CD", manager.transferPrice(400.0));
        assertEquals("D", manager.transferPrice(500.0));
        assertEquals("CM", manager.transferPrice(900.0));
        assertEquals("M", manager.transferPrice(1000.0));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
    }
    
    @Test
    public void testManagerTransferPriceInvalid() {
        Manager manager = new Manager();
        assertNull(manager.transferPrice(-1.0));
        assertNull(manager.transferPrice(4000.0));
    }
    
    @Test
    public void testRoomTypeValidation() {
        assertTrue(RoomType.isRoomType("Standard Room"));
        assertTrue(RoomType.isRoomType("Advanced Room"));
        assertTrue(RoomType.isRoomType("Deluxe Room"));
        assertFalse(RoomType.isRoomType("Invalid Room"));
    }
    
    @Test
    public void testGetFreeRooms() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 2);
        Hotel.addRoom("Deluxe Room", 103, 2);
        
        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(3, freeRooms.size());
        
        // Book one room
        Hotel.rooms.get(0).book();
        freeRooms = Hotel.getFreeRooms();
        assertEquals(2, freeRooms.size());
    }
    
    @Test
    public void testPrintAllRoomsInfo() {
        Hotel hotel = new Hotel();
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 2);
        Hotel.addRoom("Deluxe Room", 103, 2);
        
        Hotel.printAllRoomsInfo();
        String output = outContent.toString();
        assertTrue(output.contains("RoomCode: 101"));
        assertTrue(output.contains("RoomCode: 102"));
        assertTrue(output.contains("RoomCode: 103"));
    }
    
    @Test
    public void testRoomToString() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        String result = room.toString();
        assertTrue(result.contains("RoomCode: 101"));
        assertTrue(result.contains("RoomType: Standard Room"));
        assertTrue(result.contains("Capacity: 2"));
        assertTrue(result.contains("RoomState: Free"));
        assertTrue(result.contains("Price: 100.0"));
    }
    
    @Test
    public void testStateToString() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
        
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
}