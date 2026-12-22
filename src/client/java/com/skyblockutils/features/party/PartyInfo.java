package com.skyblockutils.features.party;

import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PartyInfo {
    public static boolean isInParty = false;
    public static @Nullable String leader = null;
    public static List<String> members = new ArrayList<>();

    private static final Pattern OUTGOING_INVITE = Pattern.compile("(?:\\[[^]]+] )?(\\w+) invited (?:\\[[^]]+] )?\\w+ to the party! They have \\d+ seconds to accept\\.");

    public static boolean hasParty() {
        return isInParty || leader != null || !members.isEmpty();
    }

    public static boolean isMember(String name) {
        if (name.equalsIgnoreCase(leader)) return true;
        for (String member : members) {
            if (member.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    public static boolean isLeader() {
        return !isInParty || leader == null || !leader.equalsIgnoreCase(Minecraft.getInstance().getUser().getName());
    }

    public static void handlePartyMessages(String message) {
        if (message.startsWith("You'll be partying with:")) {
            PartyListParser.INSTANCE.requestListDelayed();
            return;
        }

        if (message.contains(":")) return;

        Matcher invite = OUTGOING_INVITE.matcher(message);
        if (invite.find()) {
            String self = Minecraft.getInstance().getUser().getName();
            if (!hasParty() && invite.group(1).equalsIgnoreCase(self)) {
                isInParty = true;
                leader = self;
                members.clear();
            }
            return;
        }

        if (message.contains("has disbanded the party") ||
                message.contains("You left the party") ||
                message.contains("You have been kicked from the party by") ||
                message.contains("The party was disbanded") ||
                message.contains("You are not currently in a party")) {
            PartyListParser.INSTANCE.clear();
            return;
        }

        if (message.contains("has left the party") ||
                message.contains("has been removed from the party") ||
                message.contains("joined the party") ||
                (message.startsWith("You have joined") && message.contains("'s party")) ||
                message.contains("joined the dungeon group!") ||
                message.contains("was removed from your party because they disconnected.") ||
                message.contains("The party was transferred to") ||
                message.contains("to Party Leader")) {

            PartyListParser.INSTANCE.requestListDelayed();
        }
    }
}
