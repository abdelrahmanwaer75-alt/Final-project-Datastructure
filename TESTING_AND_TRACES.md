# Test Evidence and Representative Traces

## Execution
Run from the repository root:
```powershell
powershell -ExecutionPolicy Bypass -File .\run-tests.ps1
```
The script compiles all Java source files and runs `datastructure.tests.PowerBankDataStructureTests`. A test is counted as passed only when its assertion is true. A failing assertion prints `[FAIL]` and returns a non-zero process exit code.

## Test cases and expected results

| ID | Area | Input / operation | Expected result |
|---|---|---|---|
| BST-01 | BST insert/search | Insert 20, 10, 30; search 10 and 999; insert duplicate 20 | Search 10 succeeds, 999 absent, duplicate rejected, count 3 |
| BST-02 | BST delete | Delete leaf 20, one-child node 30, two-child node 70 from tree 50,30,70,20,40,60,80 | All succeed; in-order result 40,50,60,80 |
| BST-03 | BST update | Update key 10 to 20 | Old key absent; new key present; traversal 20,30,50 |
| Q-01 | Reservation FIFO | Enqueue 1,2,3; dequeue all | Dequeue order 1,2,3 |
| Q-02 | Queue links | Remove middle 2 and rear 3; enqueue 4 | Queue valid; dequeue order 1,4 |
| Q-03 | Queue empty/reuse | Enqueue/dequeue, then reuse | Front/rear reset and queue works again |
| WQ-01 | Waiting FIFO eligibility | W1 station 1, W2 station 2, W3 station 1; allocate station-1 bank | W1 fulfilled; W2,W3 remain in order |
| WQ-02 | Waiting cancellation | Cancel head and tail, enqueue another | Remaining order and rear link correct |
| LL-01 | Active list deletion | Delete head, middle, tail | Empty list has size 0 and can be reused |
| LL-02 | Duplicate active bank | Insert two rentals for same PowerBank | Second insertion rejected |
| LL-03 | Rental history | Append two completed rentals and search | Both retained; search succeeds; duplicate rejected |
| LL-04 | Status history | Insert timestamps out of order | Chronological order; latest lookup returns newest |
| SORT-01 | PowerBank sort | IDs 30,10,20 | 10,20,30 ascending |
| SORT-02 | Station sort | Availability 2,7,4 | 7,4,2 descending |
| SORT-03 | Reservation sort | Dates Apr 3, Apr 1, Apr 2 | Apr 1, Apr 2, Apr 3 |
| SORT-04 | Rental sort | Dates May 3, May 1, May 2 | May 1, May 2, May 3 |
| INT-01 | Rental lifecycle | Add station/bank; reserve; start; return; approve | AVAILABLE → RESERVED → RENTED → RETURNED_PENDING_REVIEW → AVAILABLE; active list empty; history +1 |
| INT-02 | Automatic assignment | Customer waits at empty station; add available bank | Waiting request fulfilled and reservation assigned to that customer and bank |
| INT-03 | Invalid operations | Invalid customer, wrong renter, nonexistent return station | Operations rejected |

## Actual results
The test program prints one `[PASS]` or `[FAIL]` line per case and a final summary. Record the actual output from a local run or CI run here before submission. Do not state that tests passed unless the test runner completed successfully.

## Representative traces

### Trace A — BST deletion (leaf, one child, two children)
Insert in order: 50, 30, 70, 20, 40, 60, 80.

Initial tree:
```text
          50
        /    \
      30      70
     /  \    /  \
   20   40  60  80
```
1. Delete 20 (leaf): remove it; `30.left = null`.
2. Delete 30 (one child): link its parent directly to node 40.
3. Delete 70 (two children): the implementation finds the minimum node in the right subtree, which is 80. Copy 80 into the 70 node and delete the original 80 leaf.
Final in-order sequence: **40, 50, 60, 80**.

### Trace B — ReservationQueue front/rear
Operations: enqueue R1, R2, R3 → remove R2 → remove R3 → enqueue R4 → dequeue twice.

| Step | Front → Rear |
|---|---|
| Start | empty |
| Enqueue R1 | R1 |
| Enqueue R2 | R1 → R2 |
| Enqueue R3 | R1 → R2 → R3 |
| Remove R2 | R1 → R3 |
| Remove R3 | R1 (rear must point to R1) |
| Enqueue R4 | R1 → R4 |
| Dequeue | R4 |
| Dequeue | empty; front = null and rear = null |

Expected dequeue order: **R1, R4**.

### Trace C — ActiveRentalList delete links
Initial: `head → L1 → L2 → L3 ← tail`.
1. Delete L1: head moves to L2.
2. Delete L2: head moves to L3; L3 remains tail.
3. Delete L3: head and tail become null; size becomes 0.
4. Insert L4: head and tail both point to L4.
Final: **head = tail = L4, size = 1**.

### Trace D — GlobalWaitingQueue station eligibility
Queue: W1(customer 101, station 1) → W2(customer 202, station 2) → W3(customer 303, station 1). Available bank B900 belongs to station 1.
- Scan from front: W1 is the first request whose preferred station matches bank B900.
- Remove W1, mark it FULFILLED and assign PowerBank ID 900.
- W2 and W3 retain their relative order.
Expected queue: **W2 → W3**; W1 has `assignedPowerBankId = 900`.

### Trace E — Complete rental lifecycle
Initial: active station S1; B501 is AVAILABLE.

| Operation | Bank status | Reservation queue | Active rentals | Completed history |
|---|---|---|---:|---:|
| Initial | AVAILABLE | empty | 0 | 0 |
| Customer 77 reserves | RESERVED | R(customer 77, B501) | 0 | 0 |
| Customer 77 starts rental | RENTED | empty | 1 | 0 |
| Customer 77 returns B501 | RETURNED_PENDING_REVIEW | empty | 0 | 1 |
| Inspection approves | AVAILABLE | empty | 0 | 1 |

The return duration and charge depend on execution time, so the automated test verifies successful completion and non-negative cost rather than asserting a fixed amount.

### Trace F — Automatic waiting assignment
1. Create active station S1 with zero inventory.
2. Customer 88 requests a reservation; no unit exists, so W1 enters the waiting queue.
3. Add B601 to S1 with AVAILABLE status.
4. The service selects the oldest eligible waiter.
5. W1 becomes FULFILLED and is assigned B601; B601 becomes RESERVED and a reservation for customer 88 is added.
Expected: waiting queue empty; reservation belongs to customer 88 and B601; B601 status RESERVED.

## Scope and limitations
These are deterministic tests of in-memory structures and service workflows. They do not establish MySQL concurrency correctness, GUI behavior, load capacity, security or complete live-database integration.
