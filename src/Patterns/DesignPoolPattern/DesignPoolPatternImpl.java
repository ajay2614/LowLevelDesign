package Patterns.DesignPoolPattern;

import java.util.ArrayList;
import java.util.List;

/**
Concise Notes for Interview:

1. Resource / Connection Pool Pattern:
   - Manages a set of reusable objects (DB connections, threads, etc.)
   - Reduces overhead of object creation/destruction
   - Tracks free vs in-use resources

2. Benefits:
   - Performance improvement
   - Limits maximum resource usage
   - Centralized management

3. Thread-Safety:
   - Method-level synchronized ensures atomic borrow/release
   - Prevents race conditions

4. Possible Improvement:
   - Use block-level synchronization or double-checked locking for singleton
   - Only synchronize critical sections, not entire methods
   - Above two ways Reduces overhead for high-frequency access
*/

//Mock DB class
class DBConnection {}

// Resource / Connection Pool Manager
class DBConnectionResourceAllocator {

    private static DBConnectionResourceAllocator dbConnectionResourceAllocator;
    private List<DBConnection> freeConnection = new ArrayList<>();
    private List<DBConnection> inUseConnection = new ArrayList<>();
    private int initialPoolSize = 3;
    private int totalPoolSize = 6;

    private DBConnectionResourceAllocator() {
        for(int i=0; i<initialPoolSize; i++) {
            freeConnection.add(new DBConnection());
        }
    }

    // Thread-safe singleton (method-level synchronized)
    public static synchronized DBConnectionResourceAllocator getInstance() {
        if(dbConnectionResourceAllocator == null) {
            dbConnectionResourceAllocator = new DBConnectionResourceAllocator();
        }
        return dbConnectionResourceAllocator;
    }

    // Borrow connection
    public synchronized DBConnection getDbConnection() {
        DBConnection dbConnection = null;

        if(!freeConnection.isEmpty()) {
            dbConnection = freeConnection.remove(freeConnection.size()-1);
            System.out.println("Reusing free connection: " + dbConnection);
        }
        else if (inUseConnection.size() < totalPoolSize) {
            dbConnection = new DBConnection();
            System.out.println("Created new connection: " + dbConnection);
        }
        else {
            System.out.println("No connections available!");
            return null;
        }

        inUseConnection.add(dbConnection);
        return dbConnection;
    }

    // Return connection
    public synchronized void returnResource(DBConnection dbConnection) {
        if(dbConnection != null) {
            inUseConnection.remove(dbConnection);
            freeConnection.add(dbConnection);
            System.out.println("Returned connection: " + dbConnection);
        }
    }

    // Optional: available free connections
    public synchronized int availableConnections() {
        return freeConnection.size();
    }
}

// Demo
public class DesignPoolPatternImpl {
    public static void main(String[] args) {
        DBConnectionResourceAllocator pool = DBConnectionResourceAllocator.getInstance();

        DBConnection c1 = pool.getDbConnection();
        DBConnection c2 = pool.getDbConnection();
        DBConnection c3 = pool.getDbConnection();
        DBConnection c4 = pool.getDbConnection(); // create new
        DBConnection c5 = pool.getDbConnection(); // create new
        DBConnection c6 = pool.getDbConnection(); // create new
        DBConnection c7 = pool.getDbConnection(); // exhausted

        System.out.println("Available connections: " + pool.availableConnections());

        pool.returnResource(c2);
        pool.returnResource(c4);

        System.out.println("Available connections after return: " + pool.availableConnections());

        DBConnection c8 = pool.getDbConnection(); // reuse returned
        System.out.println("Borrowed again: " + c8);

        System.out.println("Final available connections: " + pool.availableConnections());
    }
}
