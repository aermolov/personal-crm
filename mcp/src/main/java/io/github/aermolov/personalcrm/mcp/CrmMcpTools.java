package io.github.aermolov.personalcrm.mcp;

import io.github.aermolov.personalcrm.crm.api.Contact;
import io.github.aermolov.personalcrm.crm.api.ContactService;
import io.github.aermolov.personalcrm.crm.api.Interaction;
import io.github.aermolov.personalcrm.crm.api.InteractionService;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class CrmMcpTools {

	private final ContactService contactService;
	private final InteractionService interactionService;
	private final CurrentUser currentUser;

	public CrmMcpTools(
			ContactService contactService,
			InteractionService interactionService,
			CurrentUser currentUser) {
		this.contactService = contactService;
		this.interactionService = interactionService;
		this.currentUser = currentUser;
	}

	@McpTool(
			name = "create_contact",
			description = "Create a contact owned by the current user",
			generateOutputSchema = true)
	public Contact createContact(
			@McpToolParam(description = "Contact name", required = true) String name,
			@McpToolParam(description = "Optional email address", required = false) String email,
			@McpToolParam(description = "Optional notes", required = false) String notes) {
		String requiredName = requiredText(name, "name");
		return McpToolExecutor.execute(
				() -> contactService.create(currentUser.sub(), requiredName, email, notes));
	}

	@McpTool(
			name = "list_contacts",
			description = "List contacts owned by the current user",
			generateOutputSchema = true)
	public List<Contact> listContacts() {
		return McpToolExecutor.execute(() -> contactService.list(currentUser.sub()));
	}

	@McpTool(
			name = "search_contacts",
			description = "Search the current user's contacts by name or email",
			generateOutputSchema = true)
	public List<Contact> searchContacts(
			@McpToolParam(description = "Text to search for", required = true) String text) {
		String requiredText = requiredText(text, "text");
		return McpToolExecutor.execute(() -> contactService.search(currentUser.sub(), requiredText));
	}

	@McpTool(
			name = "log_interaction",
			description = "Log an interaction for one of the current user's contacts",
			generateOutputSchema = true)
	public Interaction logInteraction(
			@McpToolParam(description = "Contact UUID", required = true) String contactId,
			@McpToolParam(description = "ISO-8601 timestamp", required = true) String occurredAt,
			@McpToolParam(description = "Interaction summary", required = true) String summary) {
		UUID parsedContactId = parseContactId(contactId);
		OffsetDateTime parsedOccurredAt = parseOccurredAt(occurredAt);
		String requiredSummary = requiredText(summary, "summary");
		return McpToolExecutor.execute(
				() -> interactionService.log(
						currentUser.sub(), parsedContactId, parsedOccurredAt, requiredSummary));
	}

	@McpTool(
			name = "list_interactions",
			description = "List interactions for one of the current user's contacts",
			generateOutputSchema = true)
	public List<Interaction> listInteractions(
			@McpToolParam(description = "Contact UUID", required = true) String contactId) {
		UUID parsedContactId = parseContactId(contactId);
		return McpToolExecutor.execute(
				() -> interactionService.list(currentUser.sub(), parsedContactId));
	}

	private static UUID parseContactId(String value) {
		if (value == null || value.trim().isEmpty()) {
			throw McpToolExecutor.invalid("contactId must not be blank");
		}
		try {
			return UUID.fromString(value.trim());
		}
		catch (IllegalArgumentException exception) {
			throw McpToolExecutor.invalid("contactId must be a valid UUID");
		}
	}

	private static String requiredText(String value, String field) {
		if (value == null || value.trim().isEmpty()) {
			throw McpToolExecutor.invalid(field + " must not be blank");
		}
		return value.trim();
	}

	private static OffsetDateTime parseOccurredAt(String value) {
		if (value == null || value.trim().isEmpty()) {
			throw McpToolExecutor.invalid("occurredAt must not be blank");
		}
		try {
			return OffsetDateTime.parse(value.trim());
		}
		catch (DateTimeParseException exception) {
			throw McpToolExecutor.invalid("occurredAt must be a valid ISO-8601 timestamp");
		}
	}
}
