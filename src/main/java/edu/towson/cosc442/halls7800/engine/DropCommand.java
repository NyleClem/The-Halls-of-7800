package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;

/**
 * Drops a whole stack from the pack onto the floor. Equipped items are unequipped first, unless
 * they are cursed.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record DropCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "R:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (player.isEquipped(item)) {
            if (item instanceof EquippableItem e && e.isCursed()) {
                return CommandResult.rejected("The cursed " + session.describe(item).replaceFirst("^an? ", "")
                        + " won't come off!");
            }
        }
        String altarMessage = processShrine(session, item);
        if (player.isEquipped(item)) {
            if (item == player.weapon()) {
                player.setWeapon(null);
            } else {
                player.setWornArmor(null);
            }
        }
        String description = session.describe(item);
        player.inventory().remove(item, item.quantity());
        session.placeItem(player.position(), item);
        String message = "You drop " + description + ".";
        if (altarMessage != null) {
            message = altarMessage + " " + message;
        }
        return CommandResult.acted(player.actionCost(), message);
    }

    private static String processShrine(GameSession session, Item item) {
        if (session.floor().terrainAt(session.player().position()) != Terrain.ALTAR) {
            return null;
        }
        Position altar = session.player().position();
        int charges = session.floor().altarChargesAt(altar);
        if (charges == 0) {
            return null;
        }
        if (!session.identification().isIdentified(item)) {
            if (!(item instanceof EquippableItem)
                    && !(item instanceof Potion)
                    && !(item instanceof Scroll)) {
                return null;
            }
            if (!session.floor().consumeAltarCharges(altar, 1)) {
                return null;
            }
            session.identification().identify(item);
            String revealed = session.describe(item);
            if (item instanceof EquippableItem equippable) {
                return "The shrine reveals " + revealed + ". It is "
                        + (equippable.isCursed() ? "cursed" : "not cursed") + ".";
            }
            return "The shrine reveals " + revealed + ".";
        }
        if (item instanceof EquippableItem equippable && equippable.isCursed()) {
            if (charges == 1) {
                return "The shrine has only 1 charge. The curse remains.";
            }
            if (!session.floor().consumeAltarCharges(altar, 2)) {
                return null;
            }
            equippable.removeCurse();
            return "The shrine lifts the curse. It is now " + session.describe(item) + ".";
        }
        return null;
    }
}
