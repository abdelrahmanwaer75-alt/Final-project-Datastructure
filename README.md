# PowerBank Stations – PowerBank Rental Management System

## Project Overview

**PowerBank Stations** is a Java-based PowerBank Rental Management System developed as a Data Structures course project.

The system provides a simple way to manage PowerBank stations, inventory, reservations, rentals, returns, and waiting lists.

It demonstrates the practical implementation of fundamental Data Structures and Algorithms using Java, including:

- Binary Search Tree (BST)
- Queue
- Linked List
- Insertion Sort

The main goal is to organize the rental process efficiently while applying Data Structures concepts to a real-world problem.

---

## Team Members

| No. | Student Name | Student ID |
|---|---|---|
| 1 | Elsayed, Abdelrahman Mohamed Ahmed | 24100576 |
| 2 | Warda, Abdelrahman Ali Aboumangod Mohamed | 24100575 |
| 3 | Ibrahim, Mohamed Abdulrahman Abdulmawla | 24100625 |
| 4 | Elbyaa, Mohamed Hamed Ahmed | 24101840 |
| 5 | Hassan, Youssef Said Elsayad | 24102126 |
| 6 | Nafea, Moemen Shazly Gomaa Ahmed | 24100649 |

---

## Main Features

### 1. Station Management
- Manage multiple PowerBank stations.
- Store station information.
- Organize PowerBanks according to their stations.
- Check PowerBank availability.

### 2. PowerBank Inventory Management
- Add new PowerBanks.
- Search for PowerBanks.
- Update PowerBank information.
- Track PowerBank status.
- Organize inventory using a Binary Search Tree.

### 3. Reservation Management
- Create customer reservations.
- Maintain reservations in FIFO order.
- Process reservations according to availability.
- Support waiting requests when no PowerBank is available.

### 4. Waiting Queue Management
- Maintain a global waiting queue.
- Process eligible requests based on station availability.
- Assign available PowerBanks to waiting customers.
- Preserve the order of requests that cannot currently be served.

### 5. Rental Management
- Start a rental operation.
- Track active rentals.
- Update rental status.
- Store completed rental records.

### 6. Return Management
- Process PowerBank returns.
- Update PowerBank availability.
- Record return information.
- Maintain rental history.

### 7. Sorting
- Sort PowerBanks.
- Sort stations.
- Sort reservations.
- Sort rental records.

---

## Data Structures and Algorithms

The project uses manually implemented Data Structures to demonstrate how they work internally.

### 1. Binary Search Tree (BST)

The Binary Search Tree is used to organize and search PowerBank inventory.

**Main Operations:**
- Insert a PowerBank.
- Search for a PowerBank.
- Delete a PowerBank.
- Traverse the tree.

**Average Time Complexity:**

| Operation | Average Complexity |
|---|---|
| Insertion | O(log n) |
| Searching | O(log n) |
| Deletion | O(log n) |
| Traversal | O(n) |

*Note: In the worst case, an unbalanced BST may require O(n) time.*

### 2. Queue

The Queue follows the FIFO (First In, First Out) principle.

It is used to manage reservations and waiting requests.

**Main Operations:**
- Enqueue: Add a new request.
- Dequeue: Remove the first request.
- Peek: View the next request.
- Check whether the queue is empty.

**Time Complexity:**

| Operation | Complexity |
|---|---|
| Enqueue | O(1) |
| Dequeue | O(1) |
| Peek | O(1) |

### 3. Linked List

Linked Lists are used to maintain rental records and history.

They provide dynamic storage for records.

**Main Operations:**
- Add a new record.
- Remove a record.
- Search for a record.
- Traverse the list.

**Time Complexity:**

| Operation | Complexity |
|---|---|
| Insert at Head | O(1) |
| Search | O(n) |
| Traversal | O(n) |

### 4. Insertion Sort

Insertion Sort is used to organize project records.

It is applied to sorting operations such as PowerBanks, stations, reservations, and rentals.

**Time Complexity:**

| Case | Complexity |
|---|---|
| Best Case | O(n) |
| Average Case | O(n²) |
| Worst Case | O(n²) |

---

## System Workflow

The system follows a structured rental lifecycle:

```text
Customer
   |
   v
Create Reservation
   |
   v
Check PowerBank Availability
   |
   +----------------------+
   |                      |
Available              Not Available
   |                      |
   v                      v
Assign PowerBank       Add to Waiting Queue
   |                      |
   v                      v
Start Rental           Wait for Availability
   |                      |
   v                      v
Active Rental          Assign When Available
   |
   v
Return PowerBank
   |
   v
Update PowerBank Status
   |
   v
Complete Rental
   |
   v
Save Rental History