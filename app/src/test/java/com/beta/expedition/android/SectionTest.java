package com.beta.expedition.android;

import com.beta.expedition.android.model.Role;
import com.beta.expedition.android.ui.main.Section;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SectionTest {

    @Test
    public void customerSectionsMatchWebAndDesktop() {
        List<Section> sections = Section.sectionsForRole(Role.CUSTOMER);
        assertTrue(sections.contains(Section.REQUESTS));
        assertTrue(sections.contains(Section.CONTRACTS));
        assertTrue(sections.contains(Section.RATE_ORDERS));
        assertFalse(sections.contains(Section.COOPERATION));
        assertFalse(sections.contains(Section.FORWARDERS));
        assertTrue(Section.bottomTabsForRole(Role.CUSTOMER).size() <= 4);
    }

    @Test
    public void carrierSectionsExcludeRequestsAndAdmin() {
        List<Section> sections = Section.sectionsForRole(Role.CARRIER);
        assertTrue(sections.contains(Section.CONTRACTS));
        assertTrue(sections.contains(Section.COOPERATION));
        assertTrue(sections.contains(Section.MY_RATING));
        assertFalse(sections.contains(Section.REQUESTS));
        assertFalse(sections.contains(Section.FORWARDERS));
    }

    @Test
    public void adminHasForwardersSection() {
        List<Section> forwarder = Section.sectionsForRole(Role.FORWARDER);
        List<Section> admin = Section.sectionsForRole(Role.ADMIN);
        assertFalse(forwarder.contains(Section.FORWARDERS));
        assertTrue(admin.contains(Section.FORWARDERS));
        assertTrue(admin.contains(Section.DATABASE_TABLES));
        assertTrue(admin.contains(Section.STATISTICS));
    }
}
