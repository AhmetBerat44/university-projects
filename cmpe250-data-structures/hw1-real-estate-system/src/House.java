/** A listing with a unique ID, price (V), floor area (S) and ordering metadata. */
public class House {
    private String ID;
    private int V;                    // price
    private int S;                    // floor area
    private int arrival_time;         // insertion order,refreshed on every price update
    public static int arrival=1;      // global counter that takes care of arrival times
    public boolean isActive;          // gets falce once house removed or sold
    public int version;               // number of price updates so far

    House(String ID,int V,int S){
        this.ID=ID;
        this.V=V;
        this.S=S;
        this.arrival_time=arrival++;
        this.isActive=true;
        this.version=0;
    }
    /*
      Changes the price. The house gets a new arrival time (it is behaved like newly added)
      and a new versio thus earlier search results can detect the update.
     */
    public void setV(int P){
        V=P;
        arrival_time=arrival++;
        version++;
    }
    public String getID(){
        return ID;
    }
    public int getV(){
        return V;
    }
    public int getS(){
        return S;
    }
    public int getArrival_time(){
        return arrival_time;
    }

}