package net.mooctest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.Assert.*;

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

    // ==================== 状态转换测试 ====================

    @Test
    public void testFreeToBookedTransition() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.book();

        assertEquals("RoomState: Booked", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Book Room"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testFreeToCheckInTransition() {
        Room room = new Room(102, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.checkIn();

        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testBookedToCheckInTransition() {
        Room room = new Room(103, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.checkIn();

        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testBookedToFreeTransition() {
        Room room = new Room(104, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.unsubscribe();

        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Unsubscribe"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testCheckInToFreeTransition() {
        Room room = new Room(105, "Standard Room", 2, 100.0);
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());

        room.checkOut();

        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check Out"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    // ==================== 禁止的状态转换测试 ====================

    @Test(expected = IllegalStateException.class)
    public void testFreeCannotUnsubscribe() {
        Room room = new Room(201, "Standard Room", 2, 100.0);
        room.unsubscribe();
    }

    @Test(expected = IllegalStateException.class)
    public void testFreeCannotCheckOut() {
        Room room = new Room(202, "Standard Room", 2, 100.0);
        room.checkOut();
    }

    @Test(expected = IllegalStateException.class)
    public void testBookedCannotBook() {
        Room room = new Room(203, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }

    @Test(expected = IllegalStateException.class)
    public void testBookedCannotCheckOut() {
        Room room = new Room(204, "Standard Room", 2, 100.0);
        room.book();
        room.checkOut();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInCannotBook() {
        Room room = new Room(205, "Standard Room", 2, 100.0);
        room.checkIn();
        room.book();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInCannotUnsubscribe() {
        Room room = new Room(206, "Standard Room", 2, 100.0);
        room.checkIn();
        room.unsubscribe();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInCannotCheckIn() {
        Room room = new Room(207, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkIn();
    }

    // ==================== Room 构造与验证测试 ====================

    @Test
    public void testValidRoomCreation() {
        Room room = new Room(301, "Deluxe Room", 4, 200.0);
        assertEquals(301, room.getRoomCode());
        assertEquals("Deluxe Room", room.getType());
        assertEquals(4, room.getCapacity());
        assertEquals(200.0, room.getPrice(), 0.001);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRoomCodeTooSmall() {
        new Room(100, "Standard Room", 2, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRoomCodeTooLarge() {
        new Room(1000, "Standard Room", 2, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRoomCodeContains00() {
        new Room(200, "Standard Room", 2, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidRoomType() {
        new Room(302, "Invalid Room", 2, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidCapacityTooSmall() {
        new Room(303, "Standard Room", 0, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidCapacityTooLarge() {
        new Room(304, "Standard Room", 11, 100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPriceNegative() {
        new Room(305, "Standard Room", 2, -100.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPriceTooManyDecimals() {
        new Room(306, "Standard Room", 2, 100.123);
    }

    // ==================== Hotel.addRoom 测试 ====================

    @Test
    public void testAddStandardRoom() {
        Hotel.addRoom("Standard Room", 401, 2);
        assertEquals(1, Hotel.rooms.size());
        Room room = Hotel.rooms.get(0);
        assertEquals(401, room.getRoomCode());
        assertEquals("Standard Room", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(120.0, room.getPrice(), 0.001);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testAddAdvancedRoom() {
        Hotel.addRoom("Advanced Room", 402, 3);
        Room room = Hotel.rooms.get(0);
        assertEquals(402, room.getRoomCode());
        assertEquals("Advanced Room", room.getType());
        assertEquals(3, room.getCapacity());
        assertEquals(210.0, room.getPrice(), 0.001);
    }

    @Test
    public void testAddDeluxeRoom() {
        Hotel.addRoom("Deluxe Room", 403, 4);
        Room room = Hotel.rooms.get(0);
        assertEquals(403, room.getRoomCode());
        assertEquals("Deluxe Room", room.getType());
        assertEquals(4, room.getCapacity());
        assertEquals(320.0, room.getPrice(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddDuplicateRoom() {
        Hotel.addRoom("Standard Room", 404, 2);
        Hotel.addRoom("Standard Room", 404, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddRoomInvalidType() {
        Hotel.addRoom("Invalid Room", 405, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddRoomInvalidCapacity() {
        Hotel.addRoom("Standard Room", 406, 0);
    }

    // ==================== Hotel.removeRoomFromList 测试 ====================

    @Test
    public void testRemoveExistingRoom() {
        Hotel.addRoom("Standard Room", 501, 2);
        assertEquals(1, Hotel.rooms.size());
        Hotel.removeRoomFromList(501);
        assertEquals(0, Hotel.rooms.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRemoveNonExistentRoom() {
        Hotel.removeRoomFromList(502);
    }

    // ==================== Hotel.queryRoom 测试 ====================

    @Test
    public void testQueryExistingRoom() {
        Hotel.addRoom("Standard Room", 601, 2);
        Hotel.queryRoom(601);
        assertTrue(outContent.toString().contains("RoomCode: 601"));
        assertTrue(outContent.toString().contains("RoomType: Standard Room"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testQueryNonExistentRoom() {
        Hotel.queryRoom(602);
    }

    // ==================== Hotel.getFreeRooms 测试 ====================

    @Test
    public void testGetFreeRooms() {
        Hotel.addRoom("Standard Room", 701, 2);
        Hotel.addRoom("Deluxe Room", 702, 3);
        Hotel.addRoom("Advanced Room", 703, 4);

        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(3, freeRooms.size());
        // 排序验证：Deluxe Room -> Advanced Room -> Standard Room
        assertEquals("Deluxe Room", freeRooms.get(0).getType());
        assertEquals("Advanced Room", freeRooms.get(1).getType());
        assertEquals("Standard Room", freeRooms.get(2).getType());
    }

    @Test
    public void testGetFreeRoomsWithNonFreeRooms() {
        Hotel.addRoom("Standard Room", 704, 2);
        Hotel.addRoom("Deluxe Room", 705, 3);
        Hotel.rooms.get(0).book();

        List<Room> freeRooms = Hotel.getFreeRooms();
        assertEquals(1, freeRooms.size());
        assertEquals("Deluxe Room", freeRooms.get(0).getType());
    }

    // ==================== Manager.checkIn 测试 ====================

    @Test
    public void testCheckInLessThan4Days() {
        Hotel.addRoom("Standard Room", 801, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(3, 801);
        assertEquals(360.0, price, 0.001);
        assertEquals("RoomState: CheckIn", Hotel.rooms.get(0).getState().toString());
    }

    @Test
    public void testCheckIn4To7Days() {
        Hotel.addRoom("Standard Room", 802, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(5, 802);
        assertEquals(540.0, price, 0.001);
        assertEquals("RoomState: CheckIn", Hotel.rooms.get(0).getState().toString());
    }

    @Test
    public void testCheckInMoreThan7Days() {
        Hotel.addRoom("Standard Room", 803, 2);
        Manager manager = new Manager();
        double price = manager.checkIn(10, 803);
        assertEquals(960.0, price, 0.001);
        assertEquals("RoomState: CheckIn", Hotel.rooms.get(0).getState().toString());
    }

    @Test(expected = NullPointerException.class)
    public void testCheckInNonExistentRoom() {
        Manager manager = new Manager();
        manager.checkIn(3, 804);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCheckInInvalidDays() {
        Hotel.addRoom("Standard Room", 805, 2);
        Manager manager = new Manager();
        manager.checkIn(0, 805);
    }

    // ==================== Manager.transferPrice 测试 ====================

    @Test
    public void testTransferPrice() {
        Manager manager = new Manager();
        assertEquals("CXX", manager.transferPrice(120.0));
        assertEquals("M", manager.transferPrice(1000.0));
        assertEquals("IX", manager.transferPrice(9.0));
        assertEquals("XL", manager.transferPrice(40.0));
        assertEquals("XC", manager.transferPrice(90.0));
        assertEquals("CD", manager.transferPrice(400.0));
        assertEquals("CM", manager.transferPrice(900.0));
        assertEquals("MMMCMXCIX", manager.transferPrice(3999.0));
    }

    @Test
    public void testTransferPriceOutOfRange() {
        Manager manager = new Manager();
        assertNull(manager.transferPrice(-1.0));
        assertNull(manager.transferPrice(4000.0));
    }

    // ==================== Room.toString 测试 ====================

    @Test
    public void testRoomToString() {
        Room room = new Room(901, "Standard Room", 2, 100.0);
        String expected = "RoomCode: 901" + System.getProperty("line.separator")
                + "RoomType: Standard Room" + System.getProperty("line.separator")
                + "Capacity: 2" + System.getProperty("line.separator")
                + "RoomState: Free" + System.getProperty("line.separator")
                + "Price: 100.0" + System.getProperty("line.separator");
        assertEquals(expected, room.toString());
    }

    // ==================== RoomType 测试 ====================

    @Test
    public void testRoomTypeValidation() {
        assertTrue(RoomType.isRoomType("Standard Room"));
        assertTrue(RoomType.isRoomType("Advanced Room"));
        assertTrue(RoomType.isRoomType("Deluxe Room"));
        assertFalse(RoomType.isRoomType("Invalid Room"));
        assertFalse(RoomType.isRoomType(null));
        assertFalse(RoomType.isRoomType(""));
    }
}