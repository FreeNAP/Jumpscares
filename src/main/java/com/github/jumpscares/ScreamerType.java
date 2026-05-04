package com.github.jumpscares;

public enum ScreamerType {
    ANGRY_CHEST("Angry Chest", "when the player opens a chest, it closes and makes scary sounds"),
    ANGRY_WOLVES("Angry Wolves", "several wolves attack the player, exploding with bats"),
    BAT_ON_HEAD("Bat On Head", "a bat sits on the player's head with blindness"),
    BURNING_SKULL("Burning Skull", "a fiery skull flies towards the player"),
    CRAZY_GUY("Crazy Guy", "a creepy character flies towards the player"),
    CREEPY_LAUGH("Creepy Laugh", "the player hears a creepy laugh"),
    CREEPY_STATUE("Creepy Statue", "a scary statue appears rotating its head"),
    DARKNESS("Darkness", "all light sources go out around the player"),
    DONT_TURN_AROUND("Don't Turn Around", "a statue appears behind, rushes if looked at"),
    ELDER_CURSE("Elder Curse", "elder guardian curse with scary sound"),
    FAKE_CREEPER("Fake Creeper", "a fake creeper appears and wants to explode"),
    FAKE_DAMAGE("Fake Damage", "player begins to lose health, then replenished"),
    FAKE_LAVA("Fake Lava", "a pool of lava appears under the player"),
    FAKE_TNT("Fake TNT", "dynamite appears and instantly explodes"),
    FALLING_SPIDERS("Falling Spiders", "spiders spawn in the air and die"),
    FIREWORKS("Fireworks", "fireworks with scary sounds"),
    FUNERAL_MARCH("Funeral March", "the funeral march is played"),
    LIGHTNING("Lightning", "lightning bolts spawn around the player"),
    LOOK_AT_ENDER("Look At Ender", "an enderman appears, camera aimed at its head"),
    LOOK_DOWN("Look Down", "player instantly looks straight down"),
    PUMPKIN_HELMET("Pumpkin Helmet", "pumpkin overlay effect with scary sounds"),
    PUSHING_MOB("Pushing Mob", "next hit mob pushes the player far away"),
    SOMETHING_INSIDE("Something Inside", "door closes and something knocks on it"),
    SOUND_COLOSSUS("Sound Colossus", "blindness and iron colossus approach sounds"),
    SOUND_SCREAM("Sound Scream", "a random scary loud sound"),
    SOUND_STEPS("Sound Steps", "steps of an approaching person"),
    SPINNING_MOBS("Spinning Mobs", "mobs begin to rotate with scary sounds"),
    SPINNING_PLAYER("Spinning Player", "player turns in different directions"),
    THEY_ARE_WATCHING("They Are Watching", "eyes appear around the player"),
    TO_THE_HEAVEN("To The Heaven", "player is thrown high into the sky"),
    TRAP_MOB("Trap Mob", "attacked animal turns into aggressive enderman"),
    WATCHING_MOBS("Watching Mobs", "all mobs freeze and watch the player"),
    WEEPING_ANGEL("Weeping Angel", "statue attacks when not watched"),
    WELCOME_HOME("Welcome Home", "opening door spawns scary statue"),
    WINDOWS_CRASHER("Windows Crasher", "glass breaks around the player"),
    POLTERGEIST_DOORS("Poltergeist Doors", "doors open and close several times"),
    POLTERGEIST_LIGHT("Poltergeist Light", "torches flicker for a few seconds"),
    FAKE_SKELETON("Fake Skeleton", "fake skeleton runs behind the player"),
    FAKE_WARDEN("Fake Warden", "warden spawning sounds and effects"),
    SCARY_PLAYER("Scary Player", "fake player appears behind and watches"),
    IMAGE_SCREAMER("Image Screamer", "scary image appears with scary sound");

    private final String displayName;
    private final String description;

    ScreamerType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    public static ScreamerType fromName(String name) {
        try {
            return valueOf(name.toUpperCase().replace(" ", "_").replace("'", ""));
        } catch (IllegalArgumentException e) {
            for (ScreamerType t : values()) {
                if (t.name().equalsIgnoreCase(name) ||
                    t.displayName.equalsIgnoreCase(name)) return t;
            }
            return null;
        }
    }
}
