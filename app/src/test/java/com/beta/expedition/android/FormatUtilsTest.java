package com.beta.expedition.android;

import com.beta.expedition.android.util.FormatUtils;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class FormatUtilsTest {

    @Test
    public void formatsStarsAndDates() {
        assertEquals("★★★☆☆", FormatUtils.stars(3));
        assertEquals("★★★★★", FormatUtils.stars(9));
        assertEquals("13.12.2026", FormatUtils.date(LocalDate.of(2026, 12, 13)));
        assertEquals("—", FormatUtils.decimal(null));
        assertEquals("1250.5", FormatUtils.decimal(new BigDecimal("1250.5")).replace(" ", "").replace('\u00A0', ' ').replace(",", ".").trim());
    }
}
