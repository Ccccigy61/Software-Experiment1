package net.mooctest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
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
    
    // ==================== 房间状态转换测试 ====================
    
    @Test
    public void testFreeTimeStateBookTransition() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
        
        room.book();
        
        assertEquals("RoomState: Booked", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Book Room"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }
    
    @Test
    public void testFreeTimeStateCheckInTransition() {
        Room room = new Room(102, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());
        
        room.checkIn();
        
        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeTimeStateUnsubscribeForbidden() {
        Room room = new Room(103, "Standard Room", 2, 100.0);
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testFreeTimeStateCheckOutForbidden() {
        Room room = new Room(104, "Standard Room", 2, 100.0);
        room.checkOut();
    }
    
    @Test
    public void testBookedStateCheckInTransition() {
        Room room = new Room(105, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        room.checkIn();
        
        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }
    
    @Test
    public void testBookedStateUnsubscribeTransition() {
        Room room = new Room(106, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        room.unsubscribe();
        
        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Unsubscribe"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateBookForbidden() {
        Room room = new Room(107, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testBookedStateCheckOutForbidden() {
        Room room = new Room(108, "Standard Room", 2, 100.0);
        room.book();
        room.checkOut();
    }
    
    @Test
    public void testCheckInStateCheckOutTransition() {
        Room room = new Room(109, "Standard Room", 2, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        
        room.checkOut();
        
        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check Out"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateBookForbidden() {
        Room room = new Room(110, "Standard Room", 2, 100.0);
        room.checkIn();
        room.book();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateUnsubscribeForbidden() {
        Room room = new Room(111, "Standard Room", 2, 100.0);
        room.checkIn();
        room.unsubscribe();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testCheckInStateCheckInForbidden() {
        Room room = new Room(112, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkIn();
    }
    
    // ==================== 完整状态转换流程测试 ====================
    
    @Test
    public void testCompleteStateTransitionFlow() {
        Room room = new Room(113, "Standard Room", 2, 100.0);
        
        // Free -> Booked
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        // Booked -> CheckIn
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        
        // CheckIn -> Free
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }
    
    @Test
    public void testAlternativeStateTransitionFlow() {
        Room room = new Room(114, "Standard Room", 2, 100.0);
        
        // Free -> Booked
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        // Booked -> Free (unsubscribe)
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
        
        // Free -> CheckIn (direct check-in)
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }
    
    // ==================== 房间创建和验证测试 ====================
    
    @Test
    public void testRoomCreationWithValidParameters() {
        Room room = new Room(201, "Standard Room", 2, 100.0);
        assertEquals(201, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(100.0, room.getPrice(), 0.001);
        assertEquals("RoomState: Free", room.getState().toString());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCreationWithInvalidRoomCode() {
        new Room(100, "Standard Room", 2, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCreationWithInvalidType() {
        new Room(202, "Invalid Room", 2, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCreationWithInvalidCapacity() {
        new Room(203, "Standard Room", 0, 100.0);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRoomCreationWithInvalidPrice() {
        new Room(204, "Standard Room", 2, -100.0);
    }
    
    // ==================== Hotel 类测试 ====================
    
    @Test
    public void testAddRoom() {
        Hotel.addRoom("Standard Room", 301, 2);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(301, Hotel.rooms.get(0).getRoomCode());
        assertEquals(120.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testAddRoomWithAdvancedType() {
        Hotel.addRoom("Advanced Room", 302, 3);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(210.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test
    public void testAddRoomWithDeluxeType() {
        Hotel.addRoom("Deluxe Room", 303, 4);
        assertEquals(1, Hotel.rooms.size());
        assertEquals(320.0, Hotel.rooms.get(0).getPrice(), 0.001);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testAddRoomWithDuplicateCode() {
        Hotel.addRoom("Standard Room", 304, 2);
        Hotel.addRoom("Standard Room", 304, 2);
    }
    
    @Test
    public void testQueryRoom() {
        Hotel.addRoom("Standard Room", 305, 2);
        Hotel.queryRoom(305);
        assertTrue(outContent.toString().contains("RoomCode: 305"));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testQueryNonExistentRoom() {
        Hotel.queryRoom(999);
    }
    
    @Test
    public void testGetFreeRooms() {
        Hotel.addRoom("Standard Room", 306, 2);
        Hotel.addRoom("Advanced Room", 307, 3);
        Hotel.addRoom("Deluxe Room", 308, 4);
        
        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(3, freeRooms.size());
    }
    
    @Test
    public void testRemoveRoomFromList() {
        Hotel.addRoom("Standard Room", 309, 2);
        assertEquals(1, Hotel.rooms.size());
        
        Hotel.removeRoomFromList(309);
        assertEquals(0, Hotel.rooms.size());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testRemoveNonExistentRoom() {
        Hotel.removeRoomFromList(999);
    }
    
    // ==================== Manager 类测试 ====================
    
    @Test
    public void testManagerCheckInWithDiscount() {
        Manager manager = new Manager();
        Hotel.addRoom("Standard Room", 401, 2);
        
        double price = manager.checkIn(8, 401);
        assertEquals(960.0, price, 0.001);
        assertEquals("RoomState: CheckIn", Hotel.rooms.get(0).getState().toString());
    }
    
    @Test
    public void testManagerCheckInWithMediumDiscount() {
        Manager manager = new Manager();
        Hotel.addRoom("Standard Room", 402, 2);
        
        double price = manager.checkIn(5, 402);
        assertEquals(540.0, price, 0.001);
    }
    
    @Test
    public void testManagerCheckInWithoutDiscount() {
        Manager manager = new Manager();
        Hotel.addRoom("Standard Room", 403, 2);
        
        double price = manager.checkIn(3, 403);
        assertEquals(360.0, price, 0.001);
    }
    
    @Test(expected = NullPointerException.class)
    public void testManagerCheckInNonExistentRoom() {
        Manager manager = new Manager();
        manager.checkIn(3, 999);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testManagerCheckInWithInvalidDays() {
        Manager manager = new Manager();
        Hotel.addRoom("Standard Room", 404, 2);
        manager.checkIn(0, 404);
    }
    
    @Test
    public void testTransferPrice() {
        Manager manager = new Manager();
        assertEquals("C", manager.transferPrice(100.0));
        assertEquals("M", manager.transferPrice(1000.0));
        assertEquals("IV", manager.transferPrice(4.0));
        assertEquals("IX", manager.transferPrice(9.0));
        assertEquals("XL", manager.transferPrice(40.0));
        assertEquals("XC", manager.transferPrice(90.0));
        assertEquals("CD", manager.transferPrice(400.0));
        assertEquals("CM", manager.transferPrice(900.0));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
    }
    
    @Test
    public void testTransferPriceWithNullResult() {
        Manager manager = new Manager();
        assertNull(manager.transferPrice(-1.0));
        assertNull(manager.transferPrice(4000.0));
    }
    
    // ==================== RoomType 测试 ====================
    
    @Test
    public void testRoomTypeValidation() {
        assertTrue(RoomType.isRoomType("Standard Room"));
        assertTrue(RoomType.isRoomType("Advanced Room"));
        assertTrue(RoomType.isRoomType("Deluxe Room"));
        assertFalse(RoomType.isRoomType("Invalid Room"));
        assertFalse(RoomType.isRoomType(""));
        assertFalse(RoomType.isRoomType(null));
    }
    
    // ==================== 状态对象 toString 测试 ====================
    
    @Test
    public void testStateToString() {
        assertEquals("RoomState: Free", new FreeTimeState().toString());
        assertEquals("RoomState: Booked", new BookedState().toString());
        assertEquals("RoomState: CheckIn", new CheckInState().toString());
    }
}