package org.vermin.mudlib.commands;

public class FeatureCommand extends FeedbackCommand {

	protected String commandWord() {
		return "feature";
	}

	protected String reportType() {
		return "feature request";
	}

	protected String storageDirectory() {
		return "feature-requests";
	}

	protected String filePrefix() {
		return "feature";
	}
}
