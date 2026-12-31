package org.vermin.mudlib.commands;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.vermin.mudlib.DefaultRoomImpl;
import org.vermin.mudlib.Room;

import static org.junit.Assert.*;

public class FeedbackCommandTest {

	@Rule
	public TemporaryFolder temporaryFolder = new TemporaryFolder();

	@Test
	public void parsesFreeFormReport() {
		FeedbackCommand.ReportDetails report =
				FeedbackCommand.parseReport("The north door won't open.");

		assertNull(report.targetName);
		assertNull(report.itemName);
		assertEquals("The north door won't open.", report.description);
	}

	@Test
	public void parsesTargetAndMultiWordItem() {
		FeedbackCommand.ReportDetails report =
				FeedbackCommand.parseReport("target black rat item rusty iron sword -- attacks miss -- even at close range");

		assertEquals("black rat", report.targetName);
		assertEquals("rusty iron sword", report.itemName);
		assertEquals("attacks miss -- even at close range", report.description);
	}

	@Test
	public void parsesItemWithoutTarget() {
		FeedbackCommand.ReportDetails report =
				FeedbackCommand.parseReport("item rusty iron sword -- the item description is missing");

		assertNull(report.targetName);
		assertEquals("rusty iron sword", report.itemName);
	}

	@Test
	public void rejectsMissingDescription() {
		try {
			FeedbackCommand.parseReport("target black rat --  ");
			fail("Expected an empty report description to be rejected.");
		} catch(IllegalArgumentException expected) {
			assertTrue(expected.getMessage().contains("description"));
		}
	}

	@Test
	public void usesRoomDisplayDescriptionInsteadOfEmptyObjectName() {
		Room room = new DefaultRoomImpl() {
			@Override
			public String getName() {
				return "";
			}

			@Override
			public String getDescription() {
				return "Vermin city street.";
			}
		};

		assertEquals("Vermin city street.", FeedbackCommand.roomDisplayName(room));
	}

	@Test
	public void savesFeatureRequestsInSeparateDirectory() throws IOException {
		Path directory = temporaryFolder.newFolder("feature-requests").toPath();
		Path reportFile = FeedbackStore.save(directory, "feature", "feature request",
				"Aenarion", "The Old Road", "room-42", null, null, null,
				"Add a map marker for discovered locations.");
		String contents = new String(Files.readAllBytes(reportFile), StandardCharsets.UTF_8);

		assertEquals(directory, reportFile.getParent());
		assertTrue(reportFile.getFileName().toString().startsWith("feature-"));
		assertTrue(contents.contains("Type: feature request\n"));
		assertTrue(contents.contains("Status: Open\n"));
		assertTrue(contents.contains("Player: Aenarion\n"));
		assertTrue(contents.contains("Room: The Old Road (ID: room-42)\n"));
		assertTrue(contents.contains("Add a map marker for discovered locations."));
	}
}
