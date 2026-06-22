# Cost Savings Analysis: FinTech Modernization Platform

Illustrative cost model showing the savings levers of this modernization. Figures are representative
ranges for a large enterprise platform, not a specific company's numbers.

## 1. Savings levers
| Lever | Mechanism | Typical annual impact |
|---|---|---|
| Legacy/mainframe decommissioning | Retire MIPS-priced compute and licensing once the strangler completes | $1.0M - $1.5M |
| Cloud right-sizing & autoscaling | Replace static over-provisioning with demand-based autoscaling | 25% - 40% of compute spend |
| Deployment efficiency | +50% deployment frequency reduces change lead time and coordination cost | Soft savings (delivery throughput) |
| Incident reduction | Canary + auto-rollback cuts change-induced incidents | Reduced MTTR / fewer SEV events |
| Storage tiering | Hot data in primary, cold events offloaded to the lakehouse | 30% - 60% of storage spend |

## 2. Worked illustration
Assume a baseline platform run cost of $8.0M/year (legacy compute + licensing + cloud + storage):

| Category | Before | After | Saving |
|---|---|---|---|
| Mainframe/legacy compute + licensing | $1.3M | $0 | $1.3M |
| Cloud compute (right-sized + autoscaled) | $3.5M | $2.3M | $1.2M |
| Storage (tiered to lakehouse) | $1.2M | $0.6M | $0.6M |
| Operations / incident overhead | $2.0M | $1.5M | $0.5M |
| **Total** | **$8.0M** | **$4.4M** | **~$3.6M (~45%)** |

## 3. One-time investment (for ROI framing)
- Migration engineering (strangler build, ACL, reconciliation): bounded, incremental.
- Parallel-run period: temporary duplicate run cost during coexistence (weeks-to-months).
- Payback: typically < 12 months at the savings rates above.

## 4. FinOps governance to sustain savings
- Tag and allocate spend per service; review unit economics (cost per 1k postings) monthly.
- Autoscaling policies tied to throughput SLOs; scale-to-baseline off-peak.
- Continuous right-sizing; retire idle resources; enforce storage retention/tiering.

## 5. Notes
All figures are illustrative planning ranges to demonstrate the cost model and methodology. Replace
with measured baselines from a specific environment before using for a business case.
