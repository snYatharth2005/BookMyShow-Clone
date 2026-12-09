# Interview practice

Questions are prompts; answers should be developed and reviewed with the learner rather than copied from a generated key.

## Current architecture challenge

A cinema replaces a screen layout after tickets have been sold for a scheduled show. A sold physical seat disappears from the new layout. Which service approves the change? What snapshot or reference does Inventory keep? How is the customer's booking protected? What happens when a service call or event fails?

## Follow-up questions

1. Beginner: How does a physical seat differ from a show-specific seat?
2. Intermediate: Why can Booking store a show ID but not use a database foreign key to Cinema's database?
3. Advanced: What invariant must Inventory enforce when Cinema changes a show layout, and which communication pattern would you use?
4. Advanced: If Inventory confirms seats but Booking crashes before recording confirmation, how would the system recover without allocating the seats twice?

Record the learner's answers, feedback, and improved explanations here after discussion.

## Current implementation walkthrough prompts

1. Why do Cinema and Inventory store a show or movie ID without a database foreign key to another service?
2. What guarantee does `@Transactional` give inside Inventory, and why can it not cover Catalog or a payment provider?
3. Why are seat IDs sorted before acquiring PostgreSQL row locks?
4. What happens when one of three requested seats is already held? Point to the validation and transaction boundary.
5. Why can an expired hold be shown as available before a cleanup job runs?
6. What can go wrong if the HTTP response is lost after Inventory commits a hold? How would an idempotency key and lookup endpoint help?
7. How would you test double-booking prevention across two Inventory instances and measure successful allocations?

Explain each answer using the actual files in `services/`, then compare a realistic alternative. Do not describe temporary holds as completed purchases.
