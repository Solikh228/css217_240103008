interface Combatant {
    int getAttackPower();
    int getDefenseRating();
}

class BaseWarrior implements Combatant {
    public int getAttackPower() { return 15; }
    public int getDefenseRating() { return 10; }
}

abstract class CombatantDecorator implements Combatant {
    protected Combatant target;

    public CombatantDecorator(Combatant target) {
        this.target = target;
    }

    public Combatant unwrap() {
        return target;
    }

    public int getAttackPower() { return target.getAttackPower(); }
    public int getDefenseRating() { return target.getDefenseRating(); }
}

class SteelArmorDecorator extends CombatantDecorator {
    public SteelArmorDecorator(Combatant target) { super(target); }
    public int getDefenseRating() { return target.getDefenseRating() + 20; }
}

class FlamingSwordDecorator extends CombatantDecorator {
    public FlamingSwordDecorator(Combatant target) { super(target); }
    public int getAttackPower() { return target.getAttackPower() + 25; }
}

class TemporaryShieldSpell extends CombatantDecorator {
    public TemporaryShieldSpell(Combatant target) { super(target); }
    public int getDefenseRating() { return target.getDefenseRating() + 30; }
}

public class Task05 {
    public static void main(String[] args) {
        Combatant hero = new BaseWarrior();
        hero = new SteelArmorDecorator(hero);
        hero = new FlamingSwordDecorator(hero);

        TemporaryShieldSpell buffedHero = new TemporaryShieldSpell(hero);
        System.out.println("With buff -> ATK: " + buffedHero.getAttackPower() + ", DEF: " + buffedHero.getDefenseRating());

        
        Combatant afterBuff = buffedHero.unwrap();
        System.out.println("After buff -> ATK: " + afterBuff.getAttackPower() + ", DEF: " + afterBuff.getDefenseRating());
    }
}