/*
 * ExitsCommand.java
 * Created on 19.2.2005
 */
package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.vermin.mudlib.*;

/**
 * @author Ville
 */
public class ExitsCommand extends RegexCommand {

    public String[] getDispatchConfiguration() {
        return new String[] {
                "exits => exits(actor)"
        };
    }

    public void exits(Living who) {
        Room room = who.getRoom();
        Iterator it = room.findByType(Types.EXIT);
        if(it == null) {
            who.notice("There are no obvious exits.\n");
            return;
        }

        List<Exit> exits = new ArrayList<>();
        while(it.hasNext()) {
            exits.add((Exit) it.next());
        }
        if(exits.isEmpty()) {
            who.notice("There are no obvious exits.\n");
            return;
        }

        who.notice("Obvious exits are:\n");

        for(Exit e : ExitOrdering.ordered(exits, room.getId())) {
            Room r = (Room) World.get(e.getTarget(room.getId()));
            if(r == null)
                continue;
            String dir = e.getDirection(room.getId());
            who.notice(dir+" : "+r.getDescription()+"\n");
        }
    }
}
