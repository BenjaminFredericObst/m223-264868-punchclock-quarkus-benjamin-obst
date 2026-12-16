package ch.zli.m223.controller;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.microprofile.openapi.annotations.Operation;

import ch.zli.m223.dto.TimeSummaryDto;
import ch.zli.m223.service.EntryService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/statistics")
@org.eclipse.microprofile.openapi.annotations.tags.Tag(name = "Statistics", description = "Time tracking statistics")
public class StatisticsController {
    @Inject
    EntryService entryService;

    @GET
    @Path("/time-summaries")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get daily time summaries", description = "Returns total recorded time grouped by date.")
    public Map<String, String> getTimeSummaries() {
        Map<String, String> summaries = new LinkedHashMap<>();
        for (TimeSummaryDto summary : entryService.getTimeSummaries()) {
            summaries.put(summary.getDate().toString(), formatDuration(summary.getDuration()));
        }
        return summaries;
    }

    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();
        return "%02d:%02d:%02d".formatted(hours, minutes, seconds);
    }
}
