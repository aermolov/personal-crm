package io.github.aermolov.personalcrm.mcp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.aermolov.personalcrm.crm.api.Contact;
import io.github.aermolov.personalcrm.crm.api.ContactNotFoundException;
import io.github.aermolov.personalcrm.crm.api.ContactService;
import io.github.aermolov.personalcrm.crm.api.Interaction;
import io.github.aermolov.personalcrm.crm.api.InteractionService;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CrmMcpToolsTests {

	private static final String SUB = "dev-user";
	private static final UUID CONTACT_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
	private static final OffsetDateTime OCCURRED_AT = OffsetDateTime.parse("2026-01-02T03:04:05Z");

	@Mock
	private ContactService contactService;

	@Mock
	private InteractionService interactionService;

	@Test
	void createContactPassesCurrentUserToCrm() {
		CurrentUser currentUser = new CurrentUser(SUB);
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, currentUser);
		Contact contact = new Contact(CONTACT_ID, "Ada", null, null, OCCURRED_AT);
		when(contactService.create(SUB, "Ada", null, null)).thenReturn(contact);

		assertEquals(contact, tools.createContact("Ada", null, null));
		verify(contactService).create(SUB, "Ada", null, null);
	}

	@Test
	void listAndSearchPassCurrentUserToCrm() {
		CurrentUser currentUser = new CurrentUser(SUB);
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, currentUser);
		when(contactService.list(SUB)).thenReturn(List.of());
		when(contactService.search(SUB, "Ada")).thenReturn(List.of());

		assertEquals(List.of(), tools.listContacts());
		assertEquals(List.of(), tools.searchContacts("Ada"));
		verify(contactService).list(SUB);
		verify(contactService).search(SUB, "Ada");
	}

	@Test
	void logAndListInteractionsValidateAndPassParsedArguments() {
		CurrentUser currentUser = new CurrentUser(SUB);
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, currentUser);
		Interaction interaction = new Interaction(UUID.randomUUID(), CONTACT_ID, OCCURRED_AT, "Called");
		when(interactionService.log(SUB, CONTACT_ID, OCCURRED_AT, "Called")).thenReturn(interaction);
		when(interactionService.list(SUB, CONTACT_ID)).thenReturn(List.of(interaction));

		assertEquals(interaction, tools.logInteraction(CONTACT_ID.toString(), OCCURRED_AT.toString(), "Called"));
		assertEquals(List.of(interaction), tools.listInteractions(CONTACT_ID.toString()));
		verify(interactionService).log(SUB, CONTACT_ID, OCCURRED_AT, "Called");
		verify(interactionService).list(SUB, CONTACT_ID);
	}

	@Test
	void malformedIdsAndDatesFailBeforeCallingCrm() {
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, new CurrentUser(SUB));

		assertEquals("contactId must be a valid UUID",
				assertThrows(McpToolException.class,
						() -> tools.listInteractions("not-a-uuid")).getMessage());
		assertEquals("occurredAt must be a valid ISO-8601 timestamp",
				assertThrows(McpToolException.class,
						() -> tools.logInteraction(CONTACT_ID.toString(), "tomorrow", "Called")).getMessage());
	}

	@Test
	void foreignContactIsMappedToSafeToolError() {
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, new CurrentUser(SUB));
		when(interactionService.list(SUB, CONTACT_ID))
				.thenThrow(new ContactNotFoundException(CONTACT_ID));

		assertEquals("contact not found",
				assertThrows(McpToolException.class,
						() -> tools.listInteractions(CONTACT_ID.toString())).getMessage());
	}

	@Test
	void blankRequiredInputIsRejectedBeforeCallingCrm() {
		CrmMcpTools tools = new CrmMcpTools(contactService, interactionService, new CurrentUser(SUB));

		assertEquals("name must not be blank",
				assertThrows(McpToolException.class,
						() -> tools.createContact(" ", null, null)).getMessage());
		assertEquals("summary must not be blank",
				assertThrows(McpToolException.class,
						() -> tools.logInteraction(CONTACT_ID.toString(), OCCURRED_AT.toString(), " ")).getMessage());
		assertEquals("text must not be blank",
				assertThrows(McpToolException.class,
						() -> tools.searchContacts(" ")).getMessage());
		assertEquals("contactId must not be blank",
				assertThrows(McpToolException.class,
						() -> tools.listInteractions(" ")).getMessage());
	}
}
