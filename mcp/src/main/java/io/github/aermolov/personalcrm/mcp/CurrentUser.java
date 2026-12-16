package io.github.aermolov.personalcrm.mcp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

	private final String sub;

	public CurrentUser(@Value("${personal-crm.dev.user-sub}") String sub) {
		if (sub == null || sub.trim().isEmpty()) {
			throw new IllegalStateException("personal-crm.dev.user-sub must not be blank");
		}
		this.sub = sub.trim();
	}

	public String sub() {
		return sub;
	}
}
