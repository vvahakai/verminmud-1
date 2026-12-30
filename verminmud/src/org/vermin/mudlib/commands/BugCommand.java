package org.vermin.mudlib.commands;

public class BugCommand extends FeedbackCommand {

	protected String commandWord() {
		return "bug";
	}

	protected String reportType() {
		return "bug report";
	}

	protected String storageDirectory() {
		return "bug-reports";
	}

	protected String filePrefix() {
		return "bug";
	}
}
