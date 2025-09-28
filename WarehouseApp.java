package javaassign;
import java.util.*;

class Item {
    private String itemId;
    private String name;
    private int quantity;

    public Item(String itemId, String name, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
    }

    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }

    public void adjustQuantity(int qty) {
        this.quantity += qty;
    }

    @Override
    public String toString() {
        return "Item[ID=" + itemId + ", Name=" + name + ", Qty=" + quantity + "]";
    }
}

class Location {
    private String locationId;
    private Map<String, Integer> stock = new HashMap<>();

    public Location(String locationId) {
        this.locationId = locationId;
    }

    public String getLocationId() { return locationId; }

    public void addItem(Item item, int qty) {
        stock.put(item.getItemId(), stock.getOrDefault(item.getItemId(), 0) + qty);
        item.adjustQuantity(qty);
    }

    public boolean reduceItem(Item item, int qty) {
        int available = stock.getOrDefault(item.getItemId(), 0);
        if (available >= qty) {
            stock.put(item.getItemId(), available - qty);
            item.adjustQuantity(-qty);
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Location[ID=" + locationId + ", Stock=" + stock + "]";
    }
}

class InventoryRecord {
    private List<Location> locations = new ArrayList<>();

    public void addLocation(Location loc) {
        locations.add(loc);
    }

    public void showSummary() {
        System.out.println("Inventory Summary:");
        for (Location loc : locations) {
            System.out.println(loc);
        }
    }
}

class PickTask {
    private Item item;
    private Location location;
    private int qty;

    public PickTask(Item item, Location location, int qty) {
        this.item = item;
        this.location = location;
        this.qty = qty;
    }

    public boolean executePick() {
        return location.reduceItem(item, qty);
    }

    @Override
    public String toString() {
        return "PickTask[Item=" + item.getName() + ", Location=" + location.getLocationId() + ", Qty=" + qty + "]";
    }
}

class Pack {
    private List<PickTask> pickedItems = new ArrayList<>();

    public void addPick(PickTask pick) {
        pickedItems.add(pick);
    }

    public void showPackDetails() {
        System.out.println("Packed Items:");
        for (PickTask p : pickedItems) {
            System.out.println(p);
        }
    }
}

class Shipment {
    private List<Pack> packs = new ArrayList<>();

    public void addPack(Pack p) {
        packs.add(p);
    }

    public void showShipment() {
        System.out.println("Shipment Manifest:");
        for (Pack pack : packs) {
            pack.showPackDetails();
        }
    }
}

public class WarehouseApp {
    private static Scanner sc = new Scanner(System.in);
    private static Map<String, Item> items = new HashMap<>();
    private static InventoryRecord inventory = new InventoryRecord();
    private static List<PickTask> picks = new ArrayList<>();
    private static Pack currentPack = new Pack();
    private static Shipment shipment = new Shipment();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Warehouse Menu ---");
            System.out.println("1. Add Item");
            System.out.println("2. Add Location");
            System.out.println("3. Adjust Inventory");
            System.out.println("4. Create Pick Task");
            System.out.println("5. Record Pick");
            System.out.println("6. Create Pack");
            System.out.println("7. Ship Order");
            System.out.println("8. Inventory Summary");
            System.out.println("9. Exit");
            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addItem(); break;
                case 2: addLocation(); break;
                case 3: adjustInventory(); break;
                case 4: createPick(); break;
                case 5: recordPick(); break;
                case 6: createPack(); break;
                case 7: shipOrder(); break;
                case 8: inventory.showSummary(); break;
                case 9: return;
                default: System.out.println("Invalid choice");
            }
        }
    }

    private static void addItem() {
        System.out.print("Enter Item ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Item Name: ");
        String name = sc.nextLine();
        items.put(id, new Item(id, name, 0));
        System.out.println("Item added.");
    }

    private static void addLocation() {
        System.out.print("Enter Location ID: ");
        String locId = sc.nextLine();
        inventory.addLocation(new Location(locId));
        System.out.println("Location added.");
    }

    private static void adjustInventory() {
        System.out.print("Enter Item ID: ");
        String id = sc.nextLine();
        Item item = items.get(id);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }
        System.out.print("Enter Location ID: ");
        String locId = sc.nextLine();
        Location loc = new Location(locId);
        inventory.addLocation(loc);
        System.out.print("Enter Quantity: ");
        int qty = sc.nextInt();
        loc.addItem(item, qty);
        System.out.println("Inventory adjusted.");
    }

    private static void createPick() {
        System.out.print("Enter Item ID: ");
        String id = sc.nextLine();
        Item item = items.get(id);
        if (item == null) {
            System.out.println("Item not found.");
            return;
        }
        System.out.print("Enter Location ID: ");
        String locId = sc.nextLine();
        Location loc = new Location(locId);
        System.out.print("Enter Pick Quantity: ");
        int qty = sc.nextInt();
        PickTask pick = new PickTask(item, loc, qty);
        picks.add(pick);
        System.out.println("Pick Task created: " + pick);
    }

    private static void recordPick() {
        for (PickTask pick : picks) {
            if (pick.executePick()) {
                currentPack.addPick(pick);
                System.out.println("Pick recorded: " + pick);
            } else {
                System.out.println("Pick failed (insufficient stock): " + pick);
            }
        }
        picks.clear();
    }

    private static void createPack() {
        shipment.addPack(currentPack);
        System.out.println("Pack added to shipment.");
        currentPack = new Pack();
    }

    private static void shipOrder() {
        shipment.showShipment();
    }
}
