package com.orangehrm.automation.utils;

import org.testng.Assert;

import java.util.List;

public final class AssertUtils {

    private AssertUtils() {
    }

    /** Passes if at least one message in the list contains the expected text (case-insensitive). */
    public static void assertAnyContains(List<String> messages, String expectedFragment) {
        boolean found = messages.stream()
                .anyMatch(m -> m.toLowerCase().contains(expectedFragment.toLowerCase()));
        Assert.assertTrue(found,
                "Expected a message containing '" + expectedFragment + "' but found: " + messages);
    }
}
