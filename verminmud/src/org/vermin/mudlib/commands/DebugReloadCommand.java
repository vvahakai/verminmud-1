package org.vermin.mudlib.commands;

import org.vermin.mudlib.Commander;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.Wizard;
import org.vermin.mudlib.World;

public class DebugReloadCommand extends RegexCommand {

	public String[] getDispatchConfiguration() {
		return new String[] {
				"debug-reload => reload(actor)"
		};
	}

	public void reload(Wizard actor) {
		try {
			Commander.loadCommandDefinitions();
			actor.notice("Player and wizard command definitions reloaded.");
		} catch(RuntimeException e) {
			World.log("[DebugReloadCommand] Unable to reload command definitions: " + e.getMessage());
			actor.notice("Command reload failed: " + e.getMessage());
		}
	}
}
