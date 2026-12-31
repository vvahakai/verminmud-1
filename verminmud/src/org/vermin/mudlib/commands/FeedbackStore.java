package org.vermin.mudlib.commands;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

final class FeedbackStore {

	private static final DateTimeFormatter FILE_TIMESTAMP =
			DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss.SSS'Z'").withZone(ZoneOffset.UTC);

	private FeedbackStore() {}

	static Path save(Path directory, String filePrefix, String reportType, String player,
			String roomName, String roomId, String target, String item, String itemLocation,
			String description) throws IOException {
		Instant submittedAt = Instant.now();
		String reportId = UUID.randomUUID().toString();
		String fileName = filePrefix + "-" + FILE_TIMESTAMP.format(submittedAt)
				+ "-" + reportId + ".txt";
		Path reportFile = directory.resolve(fileName);
		String contents = "Report ID: " + reportId + "\n"
				+ "Type: " + field(reportType) + "\n"
				+ "Status: Open\n"
				+ "Submitted (UTC): " + submittedAt + "\n"
				+ "Player: " + field(player) + "\n"
				+ "Room: " + field(roomName) + " (ID: " + field(roomId) + ")\n"
				+ "Target: " + field(target) + "\n"
				+ "Item: " + field(item)
				+ (itemLocation == null ? "" : " (" + field(itemLocation) + ")") + "\n"
				+ "Description:\n" + description + "\n";

		Files.createDirectories(directory);
		Files.write(reportFile, contents.getBytes(StandardCharsets.UTF_8),
				StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
		return reportFile;
	}

	private static String field(String value) {
		return value == null ? "none" : value.replace('\r', ' ').replace('\n', ' ');
	}
}
