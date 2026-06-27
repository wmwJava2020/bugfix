# Evaluator notes (do not share with the candidate)

## The bug

File: `src/main/java/com/bookshop/service/OrderService.java`

```java
@Service
public class OrderService {
    ...
    // Running subtotal while an order's line items are being priced.
    private BigDecimal subtotal = BigDecimal.ZERO;

    public Order placeOrder(String customerName, List<OrderItem> items) {
        ...
        for (OrderItem item : items) {
            ...
            subtotal = subtotal.add(lineTotal);
            ...
        }
        BigDecimal total = applyLoyaltyDiscount(subtotal, totalQuantity);
        ...
    }
}
```

`subtotal` is declared as an **instance field**, and `@Service` beans are
singletons by default in Spring. The field is never reset to zero at the
start of `placeOrder`, so it keeps accumulating across every order placed
for the lifetime of the application:

- Order 1: 1 book ($32.50) -> subtotal = 32.50 -> total = $32.50 (correct)
- Order 2: 1 book ($32.50) -> subtotal = 65.00 -> total = $65.00 (should be $32.50)
- Order 3: 1 book ($32.50) -> subtotal = 97.50 -> total = $97.50 (should be $32.50)

The first order placed after a fresh app start always looks correct,
which is why the bug is easy to miss in casual testing — it only becomes
obvious once a few orders have gone through. This mirrors a very real,
common mistake: using mutable instance state for a per-request
calculation inside a singleton-scoped Spring bean.

## The fix

`subtotal` should be a local variable inside `placeOrder()`, not a field:

```java
public Order placeOrder(String customerName, List<OrderItem> items) {
    ...
    BigDecimal subtotal = BigDecimal.ZERO;
    int totalQuantity = 0;

    for (OrderItem item : items) {
        ...
        subtotal = subtotal.add(lineTotal);
        totalQuantity += item.getQuantity();
    }
    ...
}
```

(Removing the field entirely and declaring `subtotal` inside the method
is the cleanest fix. Resetting the field to zero at the top of the
method would also "work" for single-threaded use, but is a weaker fix —
a strong candidate should ideally point out that it would still be
unsafe under concurrent requests, since multiple threads would share the
same field.)

## What to look for in a strong candidate

- Notices that the bug is stateful/order-dependent rather than a one-line
  arithmetic typo — i.e. they reproduce it by placing 2+ orders, not just
  reading the discount math once.
- Identifies *why* it happens: singleton bean + mutable field used as a
  per-call accumulator.
- Proposes (or at least discusses) the concurrency angle, not just "reset
  it to zero," which shows deeper Spring/threading understanding.
- Uses the provided test (`mvn test`) to verify the fix, and ideally adds
  a test of their own (e.g., placing 3+ sequential orders).

## Included test

`src/test/java/com/bookshop/OrderServiceTest.java` has two tests:

1. `eachOrderTotalIsPricedIndependently` - places two orders back to back
   and asserts each is priced on its own. Fails on the buggy code.
2. `loyaltyDiscountAppliesAtFiveOrMoreBooks` - sanity check on the
   (correct) 10% bulk discount logic, included as a distractor so
   candidates don't assume the discount math itself is wrong.

Both tests pass once `subtotal` is made a local variable.
