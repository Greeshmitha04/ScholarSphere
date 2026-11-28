
package com.scholarsphere.contentservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentControllerTest {

    @Mock
    private ResourceRepository resources;

    @InjectMocks
    private ContentController controller;

    @Test
    void testGetAllContent() {

        when(resources.findAll()).thenReturn(java.util.List.of());

        var result = controller.all();

        assertThat(result).isEmpty();

        verify(resources).findAll();
    }

    @Test
    void testCreateContent() {

        ContentController.ResourceInput input =
            new ContentController.ResourceInput(
                "Java Programming",
                "Book",
                "https://example.com/java",
                "Java Study Material"
            );

        when(resources.save(any(ResourceEntity.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ResourceEntity result = controller.create(input);

        assertNotNull(result);
        assertEquals("Java Programming", result.getTitle());
        assertEquals("Book", result.getType());

        verify(resources).save(any(ResourceEntity.class));
    }

    @Test
    void testInvalidContent() {

        ContentController.ResourceInput input =
            new ContentController.ResourceInput(
                "",
                "Book",
                "https://example.com/java",
                "Invalid Content"
            );

        assertThrows(
            ResponseStatusException.class,
            () -> controller.create(input)
        );

        verify(resources, never()).save(any(ResourceEntity.class));
    }
}
