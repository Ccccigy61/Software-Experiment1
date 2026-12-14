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
        Hotel.rooms.clear();
    }
    
    @After
    public void restoreStreams() {
        System.setOut(originalOut);
        Hotel.rooms.clear();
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
    public void testRoomBookFromFreeState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        assertTrue(room.getState() instanceof BookedState);
    }
    
    @Test
    public void testRoomCheckInFromFreeState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
    }
    
    @Test
    public void testRoomUnsubscribeFromBookedState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.unsubscribe();
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test
    public void testRoomCheckInFromBookedState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
    }
    
    @Test
    public void testRoomCheckOutFromCheckInState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testRoomBookFromBookedState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testRoomCheckOutFromFreeState() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        room.checkOut();
    }
    
    @Test
    public void testAddRoomValid() {
        Hotel.addRoom("Standard Room", 101, 2);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(101, Hotel.rooms.get(0).getRoomCode());
        assertEquals(120.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testAddRoomAdvancedType() {
        Hotel.addRoom("Advanced Room", 101, 2);
        assertEquals(180.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testAddRoomDeluxeType() {
        Hotel.addRoom("Deluxe Room", 101, 2);
        assertEquals(240.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testAddRoomDuplicateCode() {
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Standard Room", 101, 2);
    }
    
    @Test
    public void testRemoveRoomFromList() {
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.removeRoomFromList(101);
        assertEquals(0, Hotel.rooms.size());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRemoveRoomNotExist() {
        Hotel.removeRoomFromList(999);
    }
    
    @Test
    public void testQueryRoom() {
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.queryRoom(101);
        assertTrue(outContent.toString().contains("RoomCode: 101"));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testQueryRoomNotExist() {
        Hotel.queryRoom(999);
    }
    
    @Test
    public void testGetFreeRooms() {
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 3);
        Hotel.addRoom("Deluxe Room", 103, 4);
        
        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(3, freeRooms.size());
    }
    
    @Test
    public void testGetFreeRoomsWithBookedRoom() {
        Hotel.addRoom("Standard Room", 101, 2);
        Hotel.addRoom("Advanced Room", 102, 3);
        
        Hotel.rooms.get(0).book();
        
        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(1, freeRooms.size());
        assertEquals(102, freeRooms.get(0).getRoomCode());
    }
    
    @Test
    public void testManagerCheckInValid() {
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(3, 101);
        assertEquals(360.0, price, 0.001);
        assertTrue(Hotel.rooms.get(0).getState() instanceof CheckInState);
    }
    
    @Test
    public void testManagerCheckInWithDiscount() {
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(5, 101);
        assertEquals(540.0, price, 0.001);
    }
    
    @Test
    public void testManagerCheckInWithBigDiscount() {
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(10, 101);
        assertEquals(960.0, price, 0.001);
    }
    
    @Test(expected = NullPointerException.class)
    public void testManagerCheckInRoomNotExist() {
        Manager manager = new Manager();
        manager.checkIn(3, 999);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testManagerCheckInInvalidDays() {
        Hotel.addRoom("Standard Room", 101, 2);
        Manager manager = new Manager();
        manager.checkIn(0, 101);
    }
    
    @Test
    public void testTransferPrice() {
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
    public void testTransferPriceInvalid() {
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
    public void testPrintAllRoomsInfo() {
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
    public void testRoomStateToString() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
        
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
}