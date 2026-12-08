package model;

public class InventoryObject {
    private String name;
    private int count;
    private STATUS status;
    // Inventory items
    public enum STATUS{
        BLANK,
        ITEM,
        BUS,
        GENIE_HAMMER,
        GENIE,
        WOLF,
        MS

    }

    public InventoryObject(String name,int count, STATUS status){
        this.name = name;
        this.count = count;
        this.status = STATUS.valueOf(status.name());
        if (status.equals(STATUS.BLANK)){
            this.name = "";
            this.count = 0;
        }
    }


    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public STATUS getStatus() {
        return status;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStatus(STATUS status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "InventoryObject{" +
                "name='" + name + '\'' +
                ", count=" + count +
                ", status=" + status +
                '}';
    }
}
