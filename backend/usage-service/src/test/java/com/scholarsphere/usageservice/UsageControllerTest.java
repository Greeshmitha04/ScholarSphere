
package com.scholarsphere.usageservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsageControllerTest {

    @Mock
    private UsageEventRepository events;

    @InjectMocks
    private UsageController controller;

    @Test
    void testLogUsage() {

        UsageController.UsageInput input =
            new UsageController.UsageInput(
                "101", "BOOK01", "READ"
            );

        when(events.save(any(UsageEventEntity.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        UsageEventEntity result =
            controller.log(input, null);

        assertNotNull(result);
        assertEquals("101", result.getUserId());
        assertEquals("BOOK01", result.getContentId());
        assertEquals("READ", result.getAction());

        verify(events).save(any(UsageEventEntity.class));
    }

    @Test
    void testGetAllUsage() {

        when(events.findAll()).thenReturn(List.of());

        List<UsageEventEntity> result = controller.all();

        assertTrue(result.isEmpty());

        verify(events).findAll();
    }

    @Test
    void testGetUsageByUser() {

        when(events.findByUserId("101"))
            .thenReturn(List.of());

        List<UsageEventEntity> result =
            controller.byUser("101");

        assertTrue(result.isEmpty());

        verify(events).findByUserId("101");
    }

    @Test
    void testInvalidUsage() {

        UsageController.UsageInput input =
            new UsageController.UsageInput(
                null, "BOOK01", "READ"
            );

        assertThrows(
            ResponseStatusException.class,
            () -> controller.log(input, null)
        );

        verify(events, never())
            .save(any(UsageEventEntity.class));
    }
}
