// Test script to verify auth-service error handling
const BASE_URL = 'http://localhost:8081';

async function testAuthErrors() {
  console.log('🧪 Testing Auth Service Error Handling...\n');

  // Test 1: Invalid credentials (should return 401)
  try {
    console.log('1️⃣ Testing invalid credentials...');
    const response = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: 'wrong@example.com',
        password: 'wrongpassword'
      })
    });

    console.log('Response Status:', response.status);
    const data = await response.json();
    console.log('Response Data:', data);

    if (response.status === 401) {
      console.log('✅ Correctly returns 401 for invalid credentials');
    } else {
      console.log('❌ Expected 401, got:', response.status);
    }
  } catch (error) {
    console.error('❌ Test failed:', error.message);
  }

  // Test 2: Missing password (should return 400)
  try {
    console.log('\n2️⃣ Testing missing password...');
    const response = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: 'test@example.com'
        // Missing password
      })
    });

    console.log('Response Status:', response.status);
    const data = await response.json();
    console.log('Response Data:', data);

    if (response.status === 400) {
      console.log('✅ Correctly returns 400 for missing fields');
    } else {
      console.log('❌ Expected 400, got:', response.status);
    }
  } catch (error) {
    console.error('❌ Test failed:', error.message);
  }

  // Test 3: Invalid email format (should return 400)
  try {
    console.log('\n3️⃣ Testing invalid email format...');
    const response = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: 'invalid-email',
        password: 'password123'
      })
    });

    console.log('Response Status:', response.status);
    const data = await response.json();
    console.log('Response Data:', data);

    if (response.status === 400) {
      console.log('✅ Correctly returns 400 for invalid email format');
    } else {
      console.log('❌ Expected 400, got:', response.status);
    }
  } catch (error) {
    console.error('❌ Test failed:', error.message);
  }

  // Test 4: Valid credentials (should return 200)
  try {
    console.log('\n4️⃣ Testing valid credentials...');
    const response = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: 'a@example.com',
        password: '123456'
      })
    });

    console.log('Response Status:', response.status);
    const data = await response.json();
    console.log('Response Data:', data);

    if (response.status === 200) {
      console.log('✅ Correctly returns 200 for valid credentials');
    } else {
      console.log('❌ Expected 200, got:', response.status);
    }
  } catch (error) {
    console.error('❌ Test failed:', error.message);
  }

  console.log('\n🏁 Auth Service Error Handling Test Complete!');
}

testAuthErrors();
