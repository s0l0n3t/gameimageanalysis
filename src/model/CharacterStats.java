package model;

import java.util.List;

/*
    Character stats model
 */

public class CharacterStats {
    private String nickname;
    private long coin;
    private List<InventoryObject> Inventory;

    public CharacterStats(String nickname,long coin, List<InventoryObject> Inventory){
        this.coin = coin;
        this.nickname = nickname;
        this.Inventory = Inventory;
    }

    public String getNickname() {
        return nickname;
    }

    public List<InventoryObject> getInventory() {
        return Inventory;
    }

    public long getCoin() {
        return coin;
    }

    @Override
    public String toString() {
        return "CharacterStats{" +
                "nickname='" + nickname + '\'' +
                ", coin=" + coin +
                ", Inventory=" + Inventory +
                '}';
    }
}
