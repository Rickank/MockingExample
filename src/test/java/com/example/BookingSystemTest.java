package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Arrays;
import java.util.List;


import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingSystemTest {

    @Mock
    TimeProvider timeProvider;

    @Mock
    RoomRepository roomRepository;

    @Mock
    NotificationService notificationService;

    @Mock
    Room room;

    BookingSystem bookingSystem;

    private static final String ROOM_ID = "room-1";
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 2, 1, 10, 0);
    private static final LocalDateTime FUTURE_START = LocalDateTime.of(2026, 2, 2, 10, 0);
    private static final LocalDateTime FUTURE_END = LocalDateTime.of(2026, 2, 2, 12, 0);

    @BeforeEach
    void setUp() {
        bookingSystem = new BookingSystem(timeProvider, roomRepository, notificationService);
    }

    @Test
    void shouldBookRoomWhenRoomIsAvailable() {
        // Given
        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(room.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(true);

        // When
        boolean result = bookingSystem.bookRoom(ROOM_ID, FUTURE_START, FUTURE_END);

        // Then
        assertThat(result).isTrue();
        verify(room).addBooking(any(Booking.class));
        verify(roomRepository).save(room);
    }

    @Test
    void shouldStillReturnTrueEvenIfNotificationFails() throws NotificationException {
        // Given
        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(room.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(true);
        doThrow(new NotificationException("Failed")).when(notificationService).sendBookingConfirmation(any(Booking.class));

        // When
        boolean result = bookingSystem.bookRoom(ROOM_ID, FUTURE_START, FUTURE_END);

        // Then
        assertThat(result).isTrue();
        verify(room).addBooking(any(Booking.class));
        verify(roomRepository).save(room);
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenRoomIdIsNull(String roomId) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(roomId, FUTURE_START, FUTURE_END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenStartTimeIsNull(LocalDateTime startTime) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, startTime, FUTURE_END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenEndTimeIsNull(LocalDateTime endTime) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, FUTURE_START, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Bokning kräver giltiga start- och sluttider samt rum-id");
    }

    @Test
    void shouldThrowExceptionWhenStartTimeBeforeCurrentTime() {
        // Given
        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        LocalDateTime pastTime = NOW.minusDays(1);

        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, pastTime, FUTURE_END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Kan inte boka tid i dåtid");
    }

    @Test
    void shouldThrowExceptionWhenEndTimeBeforeStartTime() {
        // Given
        when(timeProvider.getCurrentTime()).thenReturn(NOW);

        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, FUTURE_END, FUTURE_START))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sluttid måste vara efter starttid");
    }

    @Test
    void shouldThrowExceptionWhenRoomDoesNotExist() {
        // Given
        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> bookingSystem.bookRoom(ROOM_ID, FUTURE_START, FUTURE_END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Rummet existerar inte");
    }

    @Test
    void shouldReturnAvailableRooms() {
        // Given
        Room room1 = mock(Room.class);
        Room room2 = mock(Room.class);
        Room room3 = mock(Room.class);

        when(room1.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(true);
        when(room2.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(false);
        when(room3.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(true);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3));

        // When
        List<Room> availableRooms = bookingSystem.getAvailableRooms(FUTURE_START, FUTURE_END);

        // Then
        assertThat(availableRooms).hasSize(2).containsExactly(room1, room3);
    }

    @Test
    void shouldReturnEmptyListWhenNoRoomsAvailable() {
        // Given
        Room room1 = mock(Room.class);
        when(room1.isAvailable(FUTURE_START, FUTURE_END)).thenReturn(false);
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1));

        // When
        List<Room> availableRooms = bookingSystem.getAvailableRooms(FUTURE_START, FUTURE_END);

        // Then
        assertThat(availableRooms).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenStartTimeIsNullInGetAvailableRooms(LocalDateTime startTime) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.getAvailableRooms(startTime, FUTURE_END))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Måste ange både start- och sluttid");
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenEndTimeIsNullInGetAvailableRooms(LocalDateTime endTime) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.getAvailableRooms(FUTURE_START, endTime))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Måste ange både start- och sluttid");
    }

    @Test
    void shouldThrowExceptionWhenEndTimeBeforeStartTimeInGetAvailableRooms() {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.getAvailableRooms(FUTURE_END, FUTURE_START))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sluttid måste vara efter starttid");
    }

    @Test
    void shouldCancelBookingSuccessfully() {
        // Given
        String bookingId = "booking-1";
        Booking booking = new Booking(bookingId, ROOM_ID, FUTURE_START, FUTURE_END);

        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room));
        when(room.hasBooking(bookingId)).thenReturn(true);
        when(room.getBooking(bookingId)).thenReturn(booking);

        // When
        boolean result = bookingSystem.cancelBooking(bookingId);

        // Then
        assertThat(result).isTrue();
        verify(room).removeBooking(bookingId);
        verify(roomRepository).save(room);
    }

    @Test
    void shouldReturnFalseWhenBookingDoesNotExist() {
        // Given
        String bookingId = "non-existent-booking";
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room));
        when(room.hasBooking(bookingId)).thenReturn(false);

        // When
        boolean result = bookingSystem.cancelBooking(bookingId);

        // Then
        assertThat(result).isFalse();
        verify(room, never()).removeBooking(anyString());
        verify(roomRepository, never()).save(any(Room.class));
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenBookingIdIsNull(String bookingId) {
        // When/Then
        assertThatThrownBy(() -> bookingSystem.cancelBooking(bookingId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Boknings-id kan inte vara null");
    }

    @Test
    void shouldThrowExceptionWhenCancellingStartedBooking() {
        // Given
        String bookingId = "booking-1";
        LocalDateTime pastStart = NOW.minusHours(1);
        Booking booking = new Booking(bookingId, ROOM_ID, pastStart, FUTURE_END);

        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room));
        when(room.hasBooking(bookingId)).thenReturn(true);
        when(room.getBooking(bookingId)).thenReturn(booking);

        // When/Then
        assertThatThrownBy(() -> bookingSystem.cancelBooking(bookingId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Kan inte avboka påbörjad eller avslutad bokning");
    }

    @Test
    void shouldStillReturnTrueEvenIfCancellationNotificationFails() throws NotificationException {
        // Given
        String bookingId = "booking-1";
        Booking booking = new Booking(bookingId, ROOM_ID, FUTURE_START, FUTURE_END);

        when(timeProvider.getCurrentTime()).thenReturn(NOW);
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room));
        when(room.hasBooking(bookingId)).thenReturn(true);
        when(room.getBooking(bookingId)).thenReturn(booking);
        doThrow(new NotificationException("Failed")).when(notificationService).sendCancellationConfirmation(any(Booking.class));

        // When
        boolean result = bookingSystem.cancelBooking(bookingId);

        // Then
        assertThat(result).isTrue();
        verify(room).removeBooking(bookingId);
        verify(roomRepository).save(room);
    }
}