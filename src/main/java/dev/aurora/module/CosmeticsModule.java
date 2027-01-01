package dev.aurora.module;

/** What the player wears. Only you see it: the server knows nothing about it. */
public final class CosmeticsModule extends Module {
    public static final String[] HATS = {"Без шляпы", "Цилиндр", "Корона", "Нимб", "Ведьма"};
    public static final String[] WINGS = {"Без крыльев", "Ангел", "Дракон", "Бабочка", "Демон"};
    public static final String[] PETS = {"Без питомца", "Лисёнок", "Привидение", "Слайм"};
    public static final String[] CAPES = {"Без плаща", "Цвет темы", "Алый", "Ночь", "Радуга"};
    public static final String[] EMOTES = {"Нет", "Танец", "Привет", "Ура", "Дэб"};

    public final Setting hat = add(Setting.hidden("hat", 0, HATS.length - 1, 1));
    public final Setting wings = add(Setting.hidden("wings", 0, WINGS.length - 1, 1));
    public final Setting pet = add(Setting.hidden("pet", 0, PETS.length - 1, 1));
    public final Setting cape = add(Setting.hidden("cape", 0, CAPES.length - 1, 1));
    /** The emote played by the B key. */
    public final Setting emote = add(Setting.hidden("emote", 0, EMOTES.length - 1, 1));

    CosmeticsModule() {
        super("cosmetics", "Косметика", "Шляпы, крылья, питомцы", Category.MISC, true);
    }
}
