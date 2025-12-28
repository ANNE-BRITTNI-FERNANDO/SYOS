package com.syos.service;

import com.syos.exception.InvalidBillException;
import com.syos.exception.ResourceNotFoundException;
import com.syos.exception.ValidationException;
import com.syos.model.*;
import com.syos.model.enums.BillStatus;
import com.syos.model.enums.BillType;
import com.syos.repository.BillItemRepository;
import com.syos.repository.BillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("BillingService Tests")
class BillingServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private BillItemRepository billItemRepository;

    @Mock
    private InventoryService inventoryService;

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        billingService = new BillingService(billRepository, billItemRepository, inventoryService);
    }

    @Test
    @DisplayName("Should create bill successfully")
    void testCreateBill() {
        // Arrange
        Customer customer = new Customer();
        customer.setCustomerId(1);
        customer.setName("John Doe");

        User user = new User();
        user.setUserId(1);
        user.setUsername("cashier1");

        Bill bill = new Bill(BillType.STORE, customer.getCustomerId(), user.getUserId());
        bill.setBillId(1);
        bill.setSerialNo("BILL-001");

        when(billRepository.generateSerialNumber()).thenReturn("BILL-001");
        when(billRepository.create(any(Bill.class))).thenReturn(bill);

        // Act
        Bill result = billingService.createBill(BillType.STORE, customer, user);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getBillId());
        assertEquals("BILL-001", result.getSerialNo());
        verify(billRepository).generateSerialNumber();
        verify(billRepository).create(any(Bill.class));
    }

    @Test
    @DisplayName("Should throw validation exception when bill type is null")
    void testCreateBillWithNullType() {
        // Arrange
        Customer customer = new Customer();
        User user = new User();

        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            billingService.createBill(null, customer, user);
        });
    }

    @Test
    @DisplayName("Should get bill by ID")
    void testGetBillById() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setSerialNo("BILL-001");

        when(billRepository.findById(1)).thenReturn(Optional.of(bill));

        // Act
        Bill result = billingService.getBillById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getBillId());
        verify(billRepository).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when bill not found")
    void testGetBillByIdNotFound() {
        // Arrange
        when(billRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            billingService.getBillById(999);
        });
    }

    @Test
    @DisplayName("Should add item to bill successfully")
    void testAddItemToBill() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setStatus(BillStatus.OPEN);

        Item item = new Item();
        item.setItemId(1);
        item.setItemCode("ITEM-001");
        item.setItemName("Product 1");
        item.setSellingPrice(new BigDecimal("10.00"));

        Batch batch = new Batch();
        batch.setBatchId(1);
        batch.setQuantity(100);

        when(billRepository.findById(1)).thenReturn(Optional.of(bill));
        when(inventoryService.selectBatchForSale("ITEM-001", 5)).thenReturn(batch);
        when(billItemRepository.create(any(BillItem.class))).thenAnswer(invocation -> {
            BillItem billItem = invocation.getArgument(0);
            billItem.setBillItemId(1);
            return billItem;
        });
        when(billItemRepository.findByBillId(1)).thenReturn(new ArrayList<>());
        when(billRepository.findById(1)).thenReturn(Optional.of(bill));

        // Act
        BillItem result = billingService.addItemToBill(1, item, 5);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getBillItemId());
        verify(inventoryService).selectBatchForSale("ITEM-001", 5);
        verify(billItemRepository).create(any(BillItem.class));
    }

    @Test
    @DisplayName("Should deduct stock for bill")
    void testDeductStockForBill() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);

        Item item = new Item();
        item.setItemCode("ITEM-001");
        item.setItemName("Product 1");

        Batch batch = new Batch();
        batch.setBatchId(1);

        BillItem billItem = new BillItem();
        billItem.setBillItemId(1);
        billItem.setQuantity(5);
        billItem.setBatch(batch);
        billItem.setItem(item);
        billItem.setBatchId(1);
        billItem.setItemId(1);

        when(billRepository.findById(1)).thenReturn(Optional.of(bill));
        when(billItemRepository.findByBillId(1)).thenReturn(List.of(billItem));
        doNothing().when(inventoryService).deductStock(1, 5, "ITEM-001");

        // Act
        billingService.deductStockForBill(1);

        // Assert
        verify(inventoryService).deductStock(1, 5, "ITEM-001");
    }

    @Test
    @DisplayName("Should remove item from bill")
    void testRemoveItemFromBill() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setStatus(BillStatus.OPEN);

        Item item = new Item();
        item.setItemName("Product 1");

        Batch batch = new Batch();

        BillItem billItem = new BillItem();
        billItem.setBillItemId(1);
        billItem.setBill(bill);
        billItem.setItem(item);
        billItem.setBatch(batch);

        when(billItemRepository.findById(1)).thenReturn(Optional.of(billItem));
        when(billItemRepository.findByBillId(1)).thenReturn(new ArrayList<>());
        when(billRepository.findById(1)).thenReturn(Optional.of(bill));

        // Act
        billingService.removeItemFromBill(1);

        // Assert
        verify(billItemRepository).delete(1);
    }

    @Test
    @DisplayName("Should finalize bill successfully")
    void testFinalizeBill() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setSerialNo("BILL-001");
        bill.setSubtotal(BigDecimal.valueOf(100));
        bill.setTotalAmount(BigDecimal.valueOf(100));

        BillItem billItem = new BillItem();
        billItem.setBillItemId(1);
        billItem.setTotalAmount(BigDecimal.valueOf(100));

        when(billRepository.findById(1)).thenReturn(Optional.of(bill));
        when(billItemRepository.findByBillId(1)).thenReturn(List.of(billItem));

        // Act
        Bill result = billingService.finalizeBill(1);

        // Assert
        assertNotNull(result);
        verify(billRepository, atLeastOnce()).findById(1);
    }

    @Test
    @DisplayName("Should throw exception when finalizing empty bill")
    void testFinalizeBillWithNoItems() {
        // Arrange
        Bill bill = new Bill();
        bill.setBillId(1);

        when(billRepository.findById(1)).thenReturn(Optional.of(bill));
        when(billItemRepository.findByBillId(1)).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(InvalidBillException.class, () -> {
            billingService.finalizeBill(1);
        });
    }
}
