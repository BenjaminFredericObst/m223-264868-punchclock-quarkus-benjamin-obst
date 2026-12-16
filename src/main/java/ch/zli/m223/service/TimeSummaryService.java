package ch.zli.m223.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ch.zli.m223.dto.TimeSummaryDto;
import ch.zli.m223.model.Entry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;

@ApplicationScoped
public class TimeSummaryService {

    //full ai my bad :/
    
    public List<TimeSummaryDto> calculateSummaryPerDay(List<Entry> entries) {
        if (entries == null) {
            throw new BadRequestException("Entries are required");
        }

        Map<LocalDate, Duration> durationsByDate = new TreeMap<>();
        for (Entry entry : entries) {
            if (entry == null || entry.getCheckIn() == null || entry.getCheckOut() == null
                    || !entry.getCheckIn().isBefore(entry.getCheckOut())) {
                throw new BadRequestException("Each entry must have a valid check-in and check-out");
            }

            LocalDate date = entry.getCheckIn().toLocalDate();
            Duration duration = Duration.between(entry.getCheckIn(), entry.getCheckOut());
            durationsByDate.merge(date, duration, Duration::plus);
        }

        return durationsByDate.entrySet().stream()
                .map(day -> new TimeSummaryDto(day.getKey(), day.getValue()))
                .toList();
    }
}
