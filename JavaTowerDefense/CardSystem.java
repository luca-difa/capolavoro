package towerdefense;

import java.util.*;

/*
    Lista di carte
    Il giocatore pesca 3 carte per pescata (90% comune / 10% raro)
    I duplicati alzano il livello della carta, alzando i bonus
*/
public class CardSystem {

    // Enum rarità predef (comune e raro)
    public enum Rarity { COMMON, RARE }

    // Enum tipo carta in base alla rarità
    public enum CardType {
        // Comune, bonus per livello
        C_DMG, C_HP, C_FIRERATE, C_CRIT_RATE, C_CRIT_MULTI,
        // Raro, modificano il gameplay
        R_PIERCE, R_CHAIN, R_BURN, R_MULTISHOT,
        // Raro, moltiplicatori percentuali
        R_DMG_PCT, R_HP_PCT, R_FR_PCT, R_CR_PCT, R_CM_PCT
    }

    // Classe carta
    public static class Card {
        public final String   name;
        public final Rarity   rarity;
        public final CardType type;
        public int level = 1;

        // Costruttore
        Card(String name, Rarity rarity, CardType type) {
            this.name = name; this.rarity = rarity; this.type = type;
        }

        // Ritorna una descrizione in base al tipo della carta
        public String singleDesc() {
            switch (type) {
                case C_DMG:        return "+5 damage";
                case C_HP:         return "+30 max HP";
                case C_FIRERATE:   return "+0.1 fire/s";
                case C_CRIT_RATE:  return "+2% crit chance";
                case C_CRIT_MULTI: return "+10% crit dmg";
                case R_PIERCE:     return "+1 pierce";
                case R_CHAIN:      return "+1 chain hop";
                case R_BURN:       return "+3 burn dmg/s";
                case R_MULTISHOT:  return "+1 projectile";
                case R_DMG_PCT:    return "+8% damage";
                case R_HP_PCT:     return "+8% max HP";
                case R_FR_PCT:     return "+6% fire rate";
                case R_CR_PCT:     return "+4% crit rate";
                case R_CM_PCT:     return "+8% crit dmg";
                default:           return "";
            }
        }

        // Descrizione con stats scalate per livello
        public String desc() {
            switch (type) {
                case C_DMG:        return "+" + (level * 5)  + " damage";
                case C_HP:         return "+" + (level * 30) + " max HP";
                case C_FIRERATE:   return "+" + String.format("%.1f", level * 0.1) + " fire/s";
                case C_CRIT_RATE:  return "+" + (level * 2)  + "% crit chance";
                case C_CRIT_MULTI: return "+" + (level * 10) + "% crit dmg";
                case R_PIERCE:     return "Pierce " + level + " extra";
                case R_CHAIN:      return "Chain ×" + level;
                case R_BURN:       return "Burn " + (level * 3) + " dmg/s";
                case R_MULTISHOT:  return (level + 1) + " projectiles";
                case R_DMG_PCT:    return "+" + (level * 8) + "% damage";
                case R_HP_PCT:     return "+" + (level * 8) + "% max HP";
                case R_FR_PCT:     return "+" + (level * 6) + "% fire rate";
                case R_CR_PCT:     return "+" + (level * 4) + "% crit rate";
                case R_CM_PCT:     return "+" + (level * 8) + "% crit dmg";
                default:           return "";
            }
        }
    }

    // Lista di 14 carte possibili
    private static final Card[] ALL = {
        new Card("Sharp Edge",  Rarity.COMMON, CardType.C_DMG),
        new Card("Iron Shell",  Rarity.COMMON, CardType.C_HP),
        new Card("Rapid Fire",  Rarity.COMMON, CardType.C_FIRERATE),
        new Card("Keen Eye",    Rarity.COMMON, CardType.C_CRIT_RATE),
        new Card("Fatal Strike",Rarity.COMMON, CardType.C_CRIT_MULTI),
        new Card("Pierce",      Rarity.RARE,   CardType.R_PIERCE),
        new Card("Chain",       Rarity.RARE,   CardType.R_CHAIN),
        new Card("Inferno",     Rarity.RARE,   CardType.R_BURN),
        new Card("Multishot",   Rarity.RARE,   CardType.R_MULTISHOT),
        new Card("Power Surge", Rarity.RARE,   CardType.R_DMG_PCT),
        new Card("Fortress",    Rarity.RARE,   CardType.R_HP_PCT),
        new Card("Overclocked", Rarity.RARE,   CardType.R_FR_PCT),
        new Card("Eagle Eye",   Rarity.RARE,   CardType.R_CR_PCT),
        new Card("Execution",   Rarity.RARE,   CardType.R_CM_PCT),
    };

    // LinkedHashMap mantiene l'ordine di inserimento per la UI
    private final LinkedHashMap<CardType, Card> collection = new LinkedHashMap<>();

    // Pesca 3 carte casuali senza duplicati, mostra il nuovo livello del giocatore se scegliesse la carta
    public List<Card> pull() {
        // Lista carte offerte
        List<Card>   offer  = new ArrayList<>();
        // "Set" non permette duplicati per non offrire lo stesso tipo di carta
        Set<CardType> pickedTypes = new HashSet<>();

        // Genera 3 carte casuali
        for (int i = 0; i < 3; i++) {
            // In base a RARE_CHANCE sceglie la rarità della carta
            boolean wantRare = Math.random() < Constants.RARE_CHANCE;
            // Genera una carta
            Card chosen = pickCard(wantRare, pickedTypes);
            // Se la generazione non ha funzionato il fallback inverte la rarità e rigenera
            if (chosen == null) chosen = pickCard(!wantRare, pickedTypes); // fallback rarità
            
            // Se la generazione ha funzionato la carta viene aggiunta ad offer per essere mostrata all'utente
            if (chosen != null) {
                pickedTypes.add(chosen.type);
                Card display  = new Card(chosen.name, chosen.rarity, chosen.type);
                Card owned    = collection.get(chosen.type);
                display.level = (owned != null) ? owned.level + 1 : 1;
                offer.add(display);
            }
        }
        return offer;
    }

    // Metodo per generare una carta casuale date delle constraints
    private Card pickCard(boolean rare, Set<CardType> exclude) {
        Rarity r = rare ? Rarity.RARE : Rarity.COMMON;
        List<Card> pool = new ArrayList<>();
        /*
            Dalla lista di tutte le carte, seleziona solo quelle della rarità data
            e quelle non incluse nel Set "exclude"
        */
        for (Card c : ALL) if (c.rarity == r && !exclude.contains(c.type)) pool.add(c);
        if (pool.isEmpty()) return null;
        
        // Ritorna una carta casuale nel pool di carte selezionate
        return pool.get((int)(Math.random() * pool.size()));
    }

    // L'utente sceglie la carta
    public void collect(Card offered) {
        // Se la carta era già nella collezione aumenta il livello
        Card existing = collection.get(offered.type);
        if (existing != null) { existing.level++; }
        // Se la carta non era in collezione inizializza il lvl a 1 e la inserisce
        else {
            Card stored = new Card(offered.name, offered.rarity, offered.type);
            stored.level = 1;
            collection.put(offered.type, stored);
        }
    }

    // Getter della collezione di carte
    public Collection<Card> getCollection() { return collection.values(); }

    // Getters degli effetti, uno per ogni tipo di carta
    // Se il giocatore non possiede la carta, default
    public double dmgMult()    { Card c = collection.get(CardType.R_DMG_PCT);  return c != null ? 1.0 + c.level * 0.08 : 1.0; }
    public double flatDmg()    { Card c = collection.get(CardType.C_DMG);      return c != null ? c.level * 5.0  : 0; }
    public double hpMult()     { Card c = collection.get(CardType.R_HP_PCT);   return c != null ? 1.0 + c.level * 0.08 : 1.0; }
    public double flatHp()     { Card c = collection.get(CardType.C_HP);       return c != null ? c.level * 30.0 : 0; }
    public double fireMult()   { Card c = collection.get(CardType.R_FR_PCT);   return c != null ? 1.0 + c.level * 0.06 : 1.0; }
    public double flatFire()   { Card c = collection.get(CardType.C_FIRERATE); return c != null ? c.level * 0.1  : 0; }
    public int    pierce()     { Card c = collection.get(CardType.R_PIERCE);   return c != null ? c.level : 0; }
    public int    chainLevel() { Card c = collection.get(CardType.R_CHAIN);    return c != null ? c.level : 0; }
    public double burn()       { Card c = collection.get(CardType.R_BURN);     return c != null ? c.level * 3.0 : 0; }
    public int    multishot()  { Card c = collection.get(CardType.R_MULTISHOT);return c != null ? c.level + 1 : 1; }

    // Bonus probabilità danni critici
    public double critRateBonus() {
        double bonus = 0;
        Card cc = collection.get(CardType.C_CRIT_RATE); if (cc != null) bonus += cc.level * 0.02;
        Card rc = collection.get(CardType.R_CR_PCT);     if (rc != null) bonus += rc.level * 0.04;
        return bonus;
    }

    // Bonus danni critici
    public double critMultiBonus() {
        double b = 0;
        Card cc = collection.get(CardType.C_CRIT_MULTI); if (cc != null) b += cc.level * 0.10;
        Card rc = collection.get(CardType.R_CM_PCT);      if (rc != null) b += rc.level * 0.08;
        return b;
    }
}