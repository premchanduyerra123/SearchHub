// Run with mongosh against the local catalog database. Upserts preserve visibility changes.
const products = db.getSiblingDB('catalog').products;
const fixtures = [
  ['FIX-001', 'Alpha Drill', 'TOOLS', 10000, true],
  ['FIX-002', 'Alpha Drill', 'TOOLS', 12000, true],
  ['FIX-003', 'Alpha Driver', 'TOOLS', 9000, true],
  ['FIX-004', 'Alpha Hidden', 'TOOLS', 8000, false],
  ['FIX-005', 'A+B Adapter', 'ELECTRONICS', 1500, true],
  ['FIX-006', 'AB Adapter', 'ELECTRONICS', 1400, true],
  ['FIX-007', 'Alpha Notebook', 'OFFICE', 700, true],
];
let operations = fixtures.map(([id, name, category, priceCents, active]) => ({
  updateOne: {
    filter: { _id: id },
    update: {
      $setOnInsert: {
        name,
        nameKey: name.toLowerCase(),
        category,
        priceCents,
        active,
      },
    },
    upsert: true,
  },
}));
for (let i = 0; i < 50000; i++) {
  const id = `ITEM-${String(i).padStart(5, '0')}`;
  const name = `Item ${String(i).padStart(5, '0')}`;
  operations.push({
    updateOne: {
      filter: { _id: id },
      update: {
        $setOnInsert: {
          name,
          nameKey: name.toLowerCase(),
          category: ['TOOLS', 'OFFICE', 'ELECTRONICS'][i % 3],
          priceCents: 100 + i,
          active: true,
        },
      },
      upsert: true,
    },
  });
  if (operations.length >= 1000) {
    products.bulkWrite(operations);
    operations = [];
  }
}
if (operations.length) products.bulkWrite(operations);
print(`Catalog product count: ${products.countDocuments({})}`);
