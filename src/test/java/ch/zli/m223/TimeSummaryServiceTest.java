package ch.zli.m223;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.zli.m223.dto.TimeSummaryDto;
import ch.zli.m223.model.Entry;
import ch.zli.m223.service.TimeSummaryService;
import jakarta.ws.rs.BadRequestException;

class TimeSummaryServiceTest {

    @Test
    void calculateSummaryPerDay_entires_are_summed() {
        //Arrange
        var service = new TimeSummaryService();
        Entry entry1 = new Entry();
        entry1.setCheckIn(LocalDateTime.parse("2024-08-20T08:30:00"));
        entry1.setCheckOut(LocalDateTime.parse("2024-08-20T12:30:00"));
        
        Entry entry2 = new Entry();
        entry2.setCheckIn(LocalDateTime.parse("2024-08-20T13:30:00"));
        entry2.setCheckOut(LocalDateTime.parse("2024-08-20T16:30:00"));

        //Act
        List<TimeSummaryDto> result = service.calculateSummaryPerDay(List.of(entry1, entry2));

        //Assert
        assertEquals(LocalDate.of(2024, 8, 20), result.get(0).getDate());
        assertEquals(Duration.ofHours(7), result.get(0).getDuration());
    }

    @Test
    void calculateSummaryPerDay_entries_are_null() {
        //Arrange
        var service = new TimeSummaryService();

        //Assert and Act
        assertThrows(BadRequestException.class, () -> service.calculateSummaryPerDay(null));
    }

    @Test
    void calculateSummaryPerDay_checkout_null() {
        //Arrange
        var service = new TimeSummaryService();

        Entry entry1 = new Entry();
        entry1.setCheckIn(LocalDateTime.parse("2024-08-20T08:02:30"));
        entry1.setCheckOut(null);


        //Assert and Act
        assertThrows(BadRequestException.class, () -> service.calculateSummaryPerDay(List.of(entry1)));

    }

    @Test
    void calculateSummaryPerDay_entries_diffrent_days() {
        //Arrange
        var service = new TimeSummaryService();

        Entry entry1 = new Entry();
        entry1.setCheckIn(LocalDateTime.parse("2024-08-20T08:30:00"));
        entry1.setCheckOut(LocalDateTime.parse("2024-08-20T12:30:00"));

        Entry entry2 = new Entry();
        entry2.setCheckIn(LocalDateTime.parse("2024-08-21T08:30:00"));
        entry2.setCheckOut(LocalDateTime.parse("2024-08-21T12:30:00"));

        //Act

        List<TimeSummaryDto> result = service.calculateSummaryPerDay(List.of(entry1, entry2));

        //Assert
        assertEquals(Duration.ofHours(4), result.get(0).getDuration());
        assertEquals(Duration.ofHours(4), result.get(1).getDuration());
    }

}
