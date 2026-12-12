package com.oned.hostelmess.config;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Single source of "today" for the whole app, in the hostel's time zone.
 * Cloud servers usually run in UTC, so we never use the server's default zone.
 */
@Component
public class TimeProvider {

    private final ZoneId zone;

    public TimeProvider(AppProperties props) {
        this.zone = ZoneId.of(props.timezone());
    }

    public ZoneId zone() {
        return zone;
    }

    public LocalDate today() {
        return LocalDate.now(zone);
    }

    public LocalTime nowTime() {
        return LocalTime.now(zone);
    }
}
