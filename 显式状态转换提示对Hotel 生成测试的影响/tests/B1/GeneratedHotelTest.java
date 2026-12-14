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
    public void testFreeToBookedStateTransition() {
        Room room = new Room(101, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.book();

        assertEquals("RoomState: Booked", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Book Room"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testFreeToCheckInStateTransition() {
        Room room = new Room(102, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.checkIn();

        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testBookedToCheckInStateTransition() {
        Room room = new Room(103, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.checkIn();

        assertEquals("RoomState: CheckIn", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Check In"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testBookedToFreeStateTransition() {
        Room room = new Room(104, "Standard Room", 2, 100.0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.unsubscribe();

        assertEquals("RoomState: Free", room.getState().toString());
        assertTrue(outContent.toString().contains("Operation: Unsubscribe"));
        assertTrue(outContent.toString().contains("Result: Success"));
    }

    @Test
    public void testCheckInToFreeStateTransition() {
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
    public void testFreeStateCannotUnsubscribe() {
        Room room = new Room(106, "Standard Room", 2, 100.0);
        room.unsubscribe();
    }

    @Test(expected = IllegalStateException.class)
    public void testFreeStateCannotCheckOut() {
        Room room = new Room(107, "Standard Room", 2, 100.0);
        room.checkOut();
    }

    @Test(expected = IllegalStateException.class)
    public void testBookedStateCannotBook() {
        Room room = new Room(108, "Standard Room", 2, 100.0);
        room.book();
        room.book();
    }

    @Test(expected = IllegalStateException.class)
    public void testBookedStateCannotCheckOut() {
        Room room = new Room(109, "Standard Room", 2, 100.0);
        room.book();
        room.checkOut();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInStateCannotBook() {
        Room room = new Room(110, "Standard Room", 2, 100.0);
        room.checkIn();
        room.book();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInStateCannotUnsubscribe() {
        Room room = new Room(111, "Standard Room", 2, 100.0);
        room.checkIn();
        room.unsubscribe();
    }

    @Test(expected = IllegalStateException.class)
    public void testCheckInStateCannotCheckIn() {
        Room room = new Room(112, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkIn();
    }

    // ==================== 状态转换后操作验证 ====================

    @Test
    public void testStateAfterBookThenCheckInThenCheckOut() {
        Room room = new Room(113, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());

        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testStateAfterBookThenUnsubscribeThenCheckIn() {
        Room room = new Room(114, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());

        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());

        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testStateAfterCheckInThenCheckOutThenBook() {
        Room room = new Room(115, "Standard Room", 2, 100.0);
        assertEquals("RoomState: Free", room.getState().toString());

        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());

        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());

        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
    }

    // ==================== 状态转换输出验证 ====================

    @Test
    public void testBookOutputContainsRoomCode() {
        Room room = new Room(201, "Standard Room", 2, 100.0);
        room.book();
        assertTrue(outContent.toString().contains("Room: 201"));
    }

    @Test
    public void testCheckInOutputContainsRoomCode() {
        Room room = new Room(202, "Standard Room", 2, 100.0);
        room.checkIn();
        assertTrue(outContent.toString().contains("Room: 202"));
    }

    @Test
    public void testCheckOutOutputContainsRoomCode() {
        Room room = new Room(203, "Standard Room", 2, 100.0);
        room.checkIn();
        outContent.reset();
        room.checkOut();
        assertTrue(outContent.toString().contains("Room: 203"));
    }

    @Test
    public void testUnsubscribeOutputContainsRoomCode() {
        Room room = new Room(204, "Standard Room", 2, 100.0);
        room.book();
        outContent.reset();
        room.unsubscribe();
        assertTrue(outContent.toString().contains("Room: 204"));
    }

    // ==================== 状态对象验证 ====================

    @Test
    public void testInitialStateIsFreeTimeState() {
        Room room = new Room(301, "Standard Room", 2, 100.0);
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testStateAfterBookIsBookedState() {
        Room room = new Room(302, "Standard Room", 2, 100.0);
        room.book();
        assertTrue(room.getState() instanceof BookedState);
    }

    @Test
    public void testStateAfterCheckInIsCheckInState() {
        Room room = new Room(303, "Standard Room", 2, 100.0);
        room.checkIn();
        assertTrue(room.getState() instanceof CheckInState);
    }

    @Test
    public void testStateAfterCheckOutIsFreeTimeState() {
        Room room = new Room(304, "Standard Room", 2, 100.0);
        room.checkIn();
        room.checkOut();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    @Test
    public void testStateAfterUnsubscribeIsFreeTimeState() {
        Room room = new Room(305, "Standard Room", 2, 100.0);
        room.book();
        room.unsubscribe();
        assertTrue(room.getState() instanceof FreeTimeState);
    }

    // ==================== 状态转换与Hotel集成测试 ====================

    @Test
    public void testHotelAddRoomInitialStateIsFree() {
        Hotel.addRoom("Standard Room", 401, 2);
        Room room = Hotel.rooms.get(0);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    @Test
    public void testHotelRoomStateTransitionThroughManager() {
        Hotel.addRoom("Standard Room", 402, 2);
        Manager manager = new Manager();
        manager.checkIn(3, 402);
        Room room = Hotel.rooms.get(0);
        assertEquals("RoomState: CheckIn", room.getState().toString());
    }

    @Test
    public void testHotelRoomStateTransitionThroughRoomMethods() {
        Hotel.addRoom("Standard Room", 403, 2);
        Room room = Hotel.rooms.get(0);
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ==================== 状态转换异常消息验证 ====================

    @Test
    public void testBookedStateBookExceptionMessage() {
        Room room = new Room(501, "Standard Room", 2, 100.0);
        room.book();
        try {
            room.book();
            fail("Should have thrown IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Cannot book under current state"));
            assertTrue(e.getMessage().contains("RoomState: Booked"));
        }
    }

    @Test
    public void testCheckInStateCheckOutExceptionMessage() {
        Room room = new Room(502, "Standard Room", 2, 100.0);
        room.checkIn();
        try {
            room.checkIn();
            fail("Should have thrown IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Cannot check in under current state"));
            assertTrue(e.getMessage().contains("RoomState: CheckIn"));
        }
    }

    @Test
    public void testFreeStateUnsubscribeExceptionMessage() {
        Room room = new Room(503, "Standard Room", 2, 100.0);
        try {
            room.unsubscribe();
            fail("Should have thrown IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Cannot unsubscribe under current state"));
            assertTrue(e.getMessage().contains("RoomState: Free"));
        }
    }

    // ==================== 状态转换后的房间信息验证 ====================

    @Test
    public void testRoomInfoAfterStateTransition() {
        Room room = new Room(601, "Standard Room", 2, 100.0);
        String initialInfo = room.toString();
        assertTrue(initialInfo.contains("RoomState: Free"));

        room.book();
        String bookedInfo = room.toString();
        assertTrue(bookedInfo.contains("RoomState: Booked"));
        assertTrue(bookedInfo.contains("RoomCode: 601"));
        assertTrue(bookedInfo.contains("RoomType: Standard Room"));
        assertTrue(bookedInfo.contains("Capacity: 2"));
        assertTrue(bookedInfo.contains("Price: 100.0"));
    }

    @Test
    public void testStateTransitionPreservesRoomProperties() {
        Room room = new Room(602, "Deluxe Room", 3, 200.0);
        room.book();
        room.checkIn();
        room.checkOut();

        assertEquals(602, room.getRoomCode());
        assertEquals("Deluxe Room", room.getType());
        assertEquals(3, room.getCapacity());
        assertEquals(200.0, room.getPrice(), 0.001);
        assertEquals("RoomState: Free", room.getState().toString());
    }

    // ==================== 多房间状态转换测试 ====================

    @Test
    public void testMultipleRoomsStateTransitions() {
        Room room1 = new Room(701, "Standard Room", 2, 100.0);
        Room room2 = new Room(702, "Advanced Room", 3, 150.0);
        Room room3 = new Room(703, "Deluxe Room", 4, 200.0);

        room1.book();
        room2.checkIn();
        room3.book();

        assertEquals("RoomState: Booked", room1.getState().toString());
        assertEquals("RoomState: CheckIn", room2.getState().toString());
        assertEquals("RoomState: Booked", room3.getState().toString());

        room1.checkIn();
        room2.checkOut();
        room3.unsubscribe();

        assertEquals("RoomState: CheckIn", room1.getState().toString());
        assertEquals("RoomState: Free", room2.getState().toString());
        assertEquals("RoomState: Free", room3.getState().toString());
    }

    @Test
    public void testStateTransitionSequenceWithAllStates() {
        Room room = new Room(704, "Standard Room", 2, 100.0);
        
        // Free -> Booked
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        // Booked -> CheckIn
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        
        // CheckIn -> Free
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
        
        // Free -> CheckIn
        room.checkIn();
        assertEquals("RoomState: CheckIn", room.getState().toString());
        
        // CheckIn -> Free
        room.checkOut();
        assertEquals("RoomState: Free", room.getState().toString());
        
        // Free -> Booked
        room.book();
        assertEquals("RoomState: Booked", room.getState().toString());
        
        // Booked -> Free
        room.unsubscribe();
        assertEquals("RoomState: Free", room.getState().toString());
    }
}