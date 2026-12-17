import { test, expect } from '@playwright/test';

test('valid order returns 201 with an id, status, and correct total', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: {
      customerId: '202310809',
      quantity: 2,
      unitPrice: 30
    }
  });

  expect(response.status()).toBe(201);
  const order = await response.json();
  expect(order.id).toBeTruthy();
  expect(order.status).toBe('PAID');
  expect(order.total).toBe(60);
});

test('subtotal greater than 100 receives a ten percent discount', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: 'C-API-2', quantity: 2, unitPrice: 60 }
  });

  expect(response.status()).toBe(201);
  const order = await response.json();
  expect(order.total).toBeCloseTo(108, 5);
});

test('empty customer id returns 400', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: '', quantity: 1, unitPrice: 20 }
  });

  expect(response.status()).toBe(400);
});

test('zero quantity returns 400', async ({ request }) => {
  const response = await request.post('/api/orders', {
    data: { customerId: 'C-API-4', quantity: 0, unitPrice: 20 }
  });

  expect(response.status()).toBe(400);
});

test('unknown order id returns 404', async ({ request }) => {
  const response = await request.get('/api/orders/unknown-order-id-202310809');

  expect(response.status()).toBe(404);
});

test('a created order can be retrieved by its id', async ({ request }) => {
  const createResponse = await request.post('/api/orders', {
    data: { customerId: 'C-API-6', quantity: 1, unitPrice: 45 }
  });

  expect(createResponse.status()).toBe(201);
  const createdOrder = await createResponse.json();

  const readResponse = await request.get(`/api/orders/${createdOrder.id}`);

  expect(readResponse.status()).toBe(200);
  const readOrder = await readResponse.json();
  expect(readOrder.id).toBe(createdOrder.id);
  expect(readOrder.customerId).toBe('C-API-6');
  expect(readOrder.total).toBe(45);
  expect(readOrder.status).toBe('PAID');
});
