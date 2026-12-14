package datastructure.tests;

import datastructure.bst.PowerBankBST;
import datastructure.linkedlist.*;
import datastructure.models.*;
import datastructure.queue.*;
import datastructure.services.PowerBankService;
import datastructure.sorting.Sorting;

/** Dependency-free regression tests for the hand-written CSE111 structures and workflows. */
public final class PowerBankDataStructureTests {
    private static int passed, failed;
    private PowerBankDataStructureTests() {}

    public static void main(String[] args) {
        bstInsertSearchDuplicate();
        bstDeleteLeafOneChildTwoChildren();
        bstUpdateAndTraversal();
        reservationFifo();
        reservationRemoveMiddleAndRear();
        reservationEmptyReuse();
        waitingOldestEligible();
        waitingCancelHeadAndTail();
        activeListDeleteHeadMiddleTail();
        activeListRejectDuplicateBank();
        rentalHistoryAppendSearch();
        statusHistoryChronological();
        sortPowerBanks();
        sortStations();
        sortReservations();
        sortRentals();
        rentalLifecycle();
        automaticWaitingAssignment();
        invalidRentalOperations();
        System.out.println("\\nTEST SUMMARY: " + passed + " passed, " + failed + " failed.");
        if (failed != 0) throw new AssertionError("Regression test failure(s): " + failed);
    }

    private static void bstInsertSearchDuplicate() {
        PowerBankBST t = new PowerBankBST();
        check("BST insert/search/duplicate/missing", t.insert(bank(20,1)) && t.insert(bank(10,1))
            && t.insert(bank(30,1)) && !t.insert(bank(20,1)) && t.search(10)!=null
            && t.search(999)==null && t.count()==3);
    }
    private static void bstDeleteLeafOneChildTwoChildren() {
        PowerBankBST t = new PowerBankBST();
        for(long id:new long[]{50,30,70,20,40,60,80}) t.insert(bank(id,1));
        boolean ok=t.delete(20) && t.delete(30) && t.delete(70);
        PowerBank[] a=t.inOrderTraversal();
        check("BST delete leaf, one-child and two-child nodes",
            ok && ids(a).equals("40,50,60,80"));
    }
    private static void bstUpdateAndTraversal() {
        PowerBankBST t=new PowerBankBST();
        t.insert(bank(30,1)); t.insert(bank(10,1)); t.insert(bank(50,1));
        boolean ok=t.update(10,bank(20,2));
        check("BST update key and in-order traversal",ok && t.search(10)==null
            && t.search(20)!=null && t.search(20).getStationId()==2
            && ids(t.inOrderTraversal()).equals("20,30,50"));
    }
    private static void reservationFifo() {
        ReservationQueue q=new ReservationQueue();
        q.enqueue(res(1)); q.enqueue(res(2)); q.enqueue(res(3));
        check("ReservationQueue FIFO",q.dequeue().getId()==1 && q.dequeue().getId()==2
            && q.dequeue().getId()==3 && q.isEmpty());
    }
    private static void reservationRemoveMiddleAndRear() {
        ReservationQueue q=new ReservationQueue();
        q.enqueue(res(1)); q.enqueue(res(2)); q.enqueue(res(3));
        boolean ok=q.removeById(2) && q.removeById(3) && q.enqueue(res(4));
        check("ReservationQueue remove middle/rear and maintain rear",ok
            && q.dequeue().getId()==1 && q.dequeue().getId()==4 && q.isEmpty());
    }
    private static void reservationEmptyReuse() {
        ReservationQueue q=new ReservationQueue(); q.enqueue(res(7));
        check("ReservationQueue resets and can be reused",q.dequeue().getId()==7
            && q.isEmpty() && q.peek()==null && q.enqueue(res(8)) && q.dequeue().getId()==8);
    }
    private static void waitingOldestEligible() {
        GlobalWaitingQueue q=new GlobalWaitingQueue();
        WaitingRequest a=waiter(1,101,1), b=waiter(2,202,2), c=waiter(3,303,1);
        q.enqueue(a); q.enqueue(b); q.enqueue(c);
        WaitingRequest assigned=q.takeNextEligible(bank(900,1));
        WaitingRequest[] rest=q.toArray();
        check("GlobalWaitingQueue selects oldest eligible station request",assigned==a
            && "FULFILLED".equals(a.getStatus()) && a.getAssignedPowerBankId()==900L
            && rest.length==2 && rest[0]==b && rest[1]==c);
    }
    private static void waitingCancelHeadAndTail() {
        GlobalWaitingQueue q=new GlobalWaitingQueue();
        q.enqueue(waiter(1,11,1)); q.enqueue(waiter(2,22,1)); q.enqueue(waiter(3,33,1));
        boolean ok=q.cancelRequest(1) && q.cancelRequest(3) && q.enqueue(waiter(4,44,1));
        WaitingRequest[] a=q.toArray();
        check("GlobalWaitingQueue cancel head/tail and preserve queue links",ok
            && a.length==2 && a[0].getRequestId()==2 && a[1].getRequestId()==4);
    }
    private static void activeListDeleteHeadMiddleTail() {
        ActiveRentalList l=new ActiveRentalList();
        l.insert(active(1,101)); l.insert(active(2,102)); l.insert(active(3,103));
        boolean ok=l.delete(1) && l.delete(2) && l.delete(3);
        check("ActiveRentalList delete head/middle/tail and reuse",ok && l.count()==0
            && l.insert(active(4,104)) && l.search(4)!=null && l.count()==1);
    }
    private static void activeListRejectDuplicateBank() {
        ActiveRentalList l=new ActiveRentalList();
        check("ActiveRentalList rejects duplicate active PowerBank",l.insert(active(1,101))
            && !l.insert(active(2,101)) && l.count()==1);
    }
    private static void rentalHistoryAppendSearch() {
        RentalHistoryList l=new RentalHistoryList();
        RentalRecord a=completed(1,101,"2026-01-01 10:00:00"), b=completed(2,102,"2026-01-02 10:00:00");
        check("RentalHistoryList append/search/duplicate",l.insert(a) && l.insert(b)
            && !l.insert(a) && l.search(2)==b && l.count()==2 && l.toArray().length==2);
    }
    private static void statusHistoryChronological() {
        StatusHistoryList l=new StatusHistoryList();
        l.insert(new StatusHistory(1,"AVAILABLE","RESERVED","2026-03-02 10:00:00"));
        l.insert(new StatusHistory(1,"RESERVED","RENTED","2026-03-03 10:00:00"));
        l.insert(new StatusHistory(1,null,"AVAILABLE","2026-03-01 10:00:00"));
        StatusHistory[] a=l.searchByPowerBankId(1);
        check("StatusHistoryList chronological insertion/latest search",a.length==3
            && a[0].getChangeDate().startsWith("2026-03-01")
            && a[2].getChangeDate().startsWith("2026-03-03") && l.search(1)==a[2]);
    }
    private static void sortPowerBanks() {
        PowerBank[] a={bank(30,1),bank(10,1),bank(20,1)}; Sorting.sortPowerBanksById(a);
        check("Insertion sort PowerBanks ascending",ids(a).equals("10,20,30"));
    }
    private static void sortStations() {
        Station[] a={station(1,2),station(2,7),station(3,4)}; Sorting.sortStationsByAvailability(a);
        check("Insertion sort stations by availability descending",
            a[0].getId()==2 && a[1].getId()==3 && a[2].getId()==1);
    }
    private static void sortReservations() {
        Reservation[] a={new Reservation(1,1,1,"2026-04-03 10:00:00","PENDING"),
            new Reservation(2,1,1,"2026-04-01 10:00:00","PENDING"),
            new Reservation(3,1,1,"2026-04-02 10:00:00","PENDING")};
        Sorting.sortReservationsByDate(a);
        check("Insertion sort reservations oldest first",a[0].getId()==2 && a[1].getId()==3 && a[2].getId()==1);
    }
    private static void sortRentals() {
        RentalRecord[] a={completed(1,101,"2026-05-03 10:00:00"),
            completed(2,102,"2026-05-01 10:00:00"),completed(3,103,"2026-05-02 10:00:00")};
        Sorting.sortRentalsByStartDate(a);
        check("Insertion sort rentals oldest first",a[0].getId()==2 && a[1].getId()==3 && a[2].getId()==1);
    }
    private static void rentalLifecycle() {
        PowerBankService s=new PowerBankService(false);
        boolean setup=s.addStation(station(1,0)) && s.addPowerBank(501,1);
        boolean reserved=s.reservePowerBank(77,1), started=s.startRental(77,501);
        boolean returned=s.returnPowerBank(77,501,1);
        boolean pending= "RETURNED_PENDING_REVIEW".equals(s.searchPowerBank(501).getStatus());
        boolean approved=s.reviewReturnedPowerBank(501,true);
        check("Full rental lifecycle reserve/start/return/inspection",setup && reserved && started
            && returned && pending && approved && s.getActiveRentals().count()==0
            && s.getRentalHistory().count()==1 && "AVAILABLE".equals(s.searchPowerBank(501).getStatus())
            && s.getStatusHistory().count()>=4);
    }
    private static void automaticWaitingAssignment() {
        PowerBankService s=new PowerBankService(false);
        boolean setup=s.addStation(station(1,0));
        boolean queued=!s.reservePowerBank(88,1) && s.getWaitingRequests().count()==1;
        boolean added=s.addPowerBank(601,1);
        Reservation r=s.getReservations().peek();
        check("Automatic assignment when a PowerBank becomes available",setup && queued && added
            && s.getWaitingRequests().count()==0 && r!=null && r.getCustomerId()==88
            && r.getPowerBankId()==601 && "RESERVED".equals(s.searchPowerBank(601).getStatus()));
    }
    private static void invalidRentalOperations() {
        PowerBankService s=new PowerBankService(false); s.addStation(station(1,0)); s.addPowerBank(701,1);
        boolean ok=!s.reservePowerBank(0,1) && s.reservePowerBank(10,1)
            && !s.startRental(11,701) && !s.returnPowerBank(10,701,999);
        check("Service rejects invalid customer, wrong owner and invalid return station",ok);
    }

    private static PowerBank bank(long id,long station){return new PowerBank(id,"AVAILABLE",station);}
    private static Reservation res(long id){return new Reservation(id,100+id,1,500+id,"2026-01-01 10:00:00","PENDING");}
    private static WaitingRequest waiter(long id,long customer,long station){return new WaitingRequest(id,customer,station,"2026-01-01 10:00:00","WAITING");}
    private static RentalRecord active(long id,long bank){return new RentalRecord(id,10+id,bank,1,1,"2026-01-01 10:00:00",null,0,0.1);}
    private static RentalRecord completed(long id,long bank,String start){return new RentalRecord(id,10+id,bank,1,1,start,"2026-01-01 11:00:00",1.0,0.1);}
    private static Station station(long id,int available){return new Station(id,"Station "+id,available,available,true,0.10);}
    private static String ids(PowerBank[] a){StringBuilder b=new StringBuilder();for(PowerBank p:a){if(b.length()>0)b.append(',');b.append(p.getId());}return b.toString();}
    private static void check(String name,boolean ok){if(ok){passed++;System.out.println("[PASS] "+name);}else{failed++;System.out.println("[FAIL] "+name);}}
}
