/**
 * Hash map from house ID to House, using open addressing with linear probing.
 * Houses are never removed, so retired (removed or sold) IDs stay in the table
 * and cannot be added again.
 */
public class Myhashmap {
    private House[] house_list;
    private static final int list_capacity = 2000003; // prime table size

    Myhashmap(){
        house_list=new House[list_capacity];
    }

    // Adds a house. Returns false if its ID already exists (active or retired).
    public boolean push(House x){
        int address = hash(x.getID());
        while(true){
            if(house_list[address] == null){
                house_list[address] = x;
                return true;          // added
            }
            if(house_list[address].getID().equals(x.getID())){
                return false;         // active or retired
            }
            else {
                address = (address + 1) % list_capacity;
            }
        }
    }

    // horner method (base 31 ) for  ID, mapped into the table range
    public int hash(String id){
        int hash=0;
        for (int i = 0; i < id.length(); i++) {
            hash = id.charAt(i) + (31 * hash);
        }
        // Mask the sign bit so the index is never negative
        return (hash & 0x7fffffff) % list_capacity;
    }

    // Returns the table index of the ACTIVE house with this ID, or -1 if none.
    public int finder(String id) {
        int location = hash(id);
        while (true) {
            // ID was never added
            if (house_list[location] == null) {
                return -1;
            }
            if (house_list[location].getID().equals(id)) {
                // A retired house is treated as not found
                if (house_list[location].isActive) {
                    return location;
                } else {
                    return -1;
                }
            }
            location = (location + 1) % list_capacity;
        }
    }

    /** Returns the house stored at the given table index. */
    public House getHouse(int index) {
        return house_list[index];
    }
}