# Requirements and public product observations

**Status:** Discovery in progress, not a complete or approved product specification. **Observed:** 29 November 2026.

## Publicly observed behavior

- The [BookMyShow homepage](https://in.bookmyshow.com/) shows a region selector, search, sign-in, navigation for movies and other experience categories, and recommended movies.
- The [movie listing](https://in.bookmyshow.com/explore/movies?cat=MT) shows filters for language, genre, and format, plus a browse-by-cinemas path.
- A [public movie detail page](https://in.bookmyshow.com/movies/mumbai/gunmaaster-g9/ET00452908) shows title, duration, genres, certification, format, language, synopsis, cast, reviews, and a Book tickets action.
- A [BookMyShow support article](https://support.bookmyshow.com/support/solutions/articles/4000188743-how-to-avail-an-offer-on-bookmyshow-) describes selecting a movie, cinema, date, time, and seats before an order summary and payment. The article was last modified in 2022; the current interactive checkout remains unverified.
- A [support article about incomplete transactions](https://support.bookmyshow.com/support/solutions/articles/4000159867-transaction-didn-t-go-thru-and-seats-appeared-to-be-blocked) describes temporary seat blocking. It was last modified in 2021, so it does not establish current timeout policy. CineBook's proposed five-minute hold is our own policy.
- A [support article about missing confirmations](https://support.bookmyshow.com/support/solutions/articles/4000188287-my-amount-was-charged-but-i-haven-t-received-the-sms-email-confirmation-) identifies an important failure case: payment may be charged without a visible booking confirmation. Its handling is product guidance, not evidence of internal architecture.

These observations describe visible pages only. They do not reveal BookMyShow's internal services, database model, checkout algorithms, or payment architecture. The booking flow, seat UI, account flow, and mobile layouts still need direct study. Do not copy protected assets, private APIs, or source code.

## CineBook requirements to validate

The user's project brief proposes movie discovery, city/cinema/show selection, seat reservation, booking, test payment, confirmation, history, administration, and operational recovery. Proposed engineering requirements include preventing double booking across instances, all-or-nothing multi-seat reservations, short local transactions, database-per-service ownership, idempotent payment handling, and measured performance. These are CineBook goals, not claims about BookMyShow's implementation.

## Proposed first product slice

**Proposal, awaiting learner review:** one city, movie discovery, a movie detail page, and real scheduled show listing, ending before seat selection. This slice tests the Catalog/Cinema boundary and makes the user journey visible without pretending a booking has occurred. A broader first slice could include reservations, but it would require the Inventory and Booking failure design before any credible checkout UI. An admin-only first slice would simplify data entry but give less evidence about the customer journey.

For this slice, define movie publication, show scheduling and cancellation, timezone handling, empty and loading states, accessibility, and behavior when a movie has no upcoming shows. Catalog owns movie metadata; Cinema owns venues and scheduled shows. Cross-context movie references are IDs or deliberate snapshots, not database foreign keys. This boundary remains proposed.

## Next discovery work

For each visible user journey, record actor, goal, steps, inputs, outputs, error and empty states, and open questions. Choose an initial movie-ticket MVP before turning the broader brief into implementation tasks. Revisit the proposed service boundaries against those journeys.
