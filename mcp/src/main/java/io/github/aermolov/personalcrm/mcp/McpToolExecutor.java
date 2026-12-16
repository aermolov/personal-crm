package io.github.aermolov.personalcrm.mcp;

import io.github.aermolov.personalcrm.crm.api.ContactNotFoundException;
import io.github.aermolov.personalcrm.crm.api.CrmException;
import io.github.aermolov.personalcrm.crm.api.InvalidInputException;
import java.util.function.Supplier;

final class McpToolExecutor {

	private McpToolExecutor() {
	}

	static <T> T execute(Supplier<T> operation) {
		try {
			return operation.get();
		}
		catch (ContactNotFoundException exception) {
			throw new McpToolException("contact not found");
		}
		catch (InvalidInputException exception) {
			throw new McpToolException(exception.getMessage());
		}
		catch (CrmException exception) {
			throw new McpToolException("CRM operation failed");
		}
	}

	static McpToolException invalid(String message) {
		return new McpToolException(message);
	}
}
