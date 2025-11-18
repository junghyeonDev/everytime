const visibilityClassName = 'visible';
const validityClassName = 'valid';
const getElementByRel = (form, rel) => {
    return form.querySelector(`:scope [rel=${rel}]`);
};

const registerForm = window.document.getElementById('register-form');
const studentClassSelect = window.document.getElementById('student-class-select');
const emailRegex = new RegExp('^([A-Za-z0-9](\\.|_){0,1})+[A-Za-z0-9]\\@([A-Za-z0-9])+((\\.){0,1}[A-Za-z0-9]){2}\\.[a-z]{2,4}$');
const nicknameRegex = new RegExp('^([0-9a-zA-Z가-힣]{2,10})$');
const idRegex = new RegExp('^([0-9a-zA-Z]{2,20})$');
const passwordRegex = new RegExp('^([0-9a-zA-Z`~!@#$%^&*()\\-_=+\\[{\\]}\\\\|;:\'",<.>/?]{8,100})$');

const collegeInput = getElementByRel(registerForm, 'college-input');
const emailInput = getElementByRel(registerForm, 'email-input');
const nicknameInput = getElementByRel(registerForm, 'nickname-input');
const idInput = getElementByRel(registerForm, 'id-input');
const passwordInput = getElementByRel(registerForm, 'password-input');
const passwordCheckInput = getElementByRel(registerForm, 'password-check-input');

const validateEmailInput = () => {
    const warningElement = emailInput.parentNode.querySelector(':scope > .warning');
    warningElement.classList.remove(visibilityClassName);
    warningElement.classList.remove(validityClassName);
    const email = emailInput.value;
    if (!emailRegex.test(email)) {
        warningElement.innerText = '올바른 이메일을 입력해 주세요.';
        warningElement.classList.add(visibilityClassName);
        return;
    }
    const emailCheckXhr = new XMLHttpRequest();
    emailCheckXhr.open('POST', `check-email?email=${email}`)
    emailCheckXhr.onreadystatechange = () => {
        if (emailCheckXhr.readyState === XMLHttpRequest.DONE) {
            if (emailCheckXhr.status >= 200 && emailCheckXhr.status < 300) {
                const response = parseInt(emailCheckXhr.responseText);
                switch (response) {
                    case 0:
                        warningElement.innerText = '사용 가능한 이메일입니다.';
                        warningElement.classList.add(visibilityClassName);
                        warningElement.classList.add(validityClassName);
                        break;
                    case 1:
                        warningElement.innerText = '해당 이메일은 이미 사용중입니다.';
                        warningElement.classList.add(visibilityClassName);
                        break;
                    default:
                        warningElement.innerText = '올바른 이메일을 입력해주세요.';
                        warningElement.classList.add(visibilityClassName);
                        break;
                }
            }
        }
    };
    emailCheckXhr.send();
};
const validateNicknameInput = () => {
    const warningElement = nicknameInput.parentNode.querySelector(':scope > .warning');
    warningElement.classList.remove(visibilityClassName);
    warningElement.classList.remove(validityClassName);
    const nickname = nicknameInput.value;
    if (!nicknameRegex.test(nickname)) {
        warningElement.innerText = '2~10자 사이의 올바른 닉네임을 입력해주세요.';
        warningElement.classList.add(visibilityClassName);
        return;
    }
    const nicknameCheckXhr = new XMLHttpRequest();
    nicknameCheckXhr.open('POST', `check-nickname?nickname=${nickname}`)
    nicknameCheckXhr.onreadystatechange = () => {
        if (nicknameCheckXhr.readyState === XMLHttpRequest.DONE) {
            if (nicknameCheckXhr.status >= 200 && nicknameCheckXhr.status < 300) {
                const response = parseInt(nicknameCheckXhr.responseText);
                switch (response) {
                    case 0:
                        warningElement.innerText = '사용 가능한 닉네임입니다.';
                        warningElement.classList.add(visibilityClassName);
                        warningElement.classList.add(validityClassName);
                        break;
                    case 1:
                        warningElement.innerText = '해당 닉네임은 이미 사용중입니다..';
                        warningElement.classList.add(visibilityClassName);
                        break;
                    default:
                        warningElement.innerText = '2~10자 사이의 올바른 닉네임을 입력해주세요.';
                        warningElement.classList.add(visibilityClassName);
                        break;
                }
            }
        }
    };
    nicknameCheckXhr.send();
};
const validateIdInput = () => {
    const warningElement = idInput.parentNode.querySelector(':scope > .warning');
    warningElement.classList.remove(visibilityClassName);
    warningElement.classList.remove(validityClassName);
    const id = idInput.value;
    if (!idRegex.test(id)) {
        warningElement.innerText = '2~20자 사이의 알파벳 대소문자 및 숫자로 이루어진 아이디를 입력해 주세요.';
        warningElement.classList.add(visibilityClassName);
        return;
    }
    const idCheckXhr = new XMLHttpRequest();
    idCheckXhr.open('POST', `check-id?id=${id}`)
    idCheckXhr.onreadystatechange = () => {
        if (idCheckXhr.readyState === XMLHttpRequest.DONE) {
            if (idCheckXhr.status >= 200 && idCheckXhr.status < 300) {
                const response = parseInt(idCheckXhr.responseText);
                switch (response) {
                    case 0:
                        warningElement.innerText = '사용 가능한 아이디입니다.';
                        warningElement.classList.add(visibilityClassName);
                        warningElement.classList.add(validityClassName);
                        break;
                    case 1:
                        warningElement.innerText = '해당 아이디는 이미 사용중입니다..';
                        warningElement.classList.add(visibilityClassName);
                        break;
                    default:
                        warningElement.innerText = '2~20자 사이의 알파벳 대소문자 및 숫자로 이루어진 아이디를 입력해주세요.';
                        warningElement.classList.add(visibilityClassName);
                        break;
                }
            }
        }
    };
    idCheckXhr.send();
};
const validatePasswordInput = () => {
    const warningElement = passwordInput.parentNode.querySelector(':scope > .warning');
    warningElement.classList.remove(visibilityClassName);
    const password = passwordInput.value;
    if (!passwordRegex.test(password)) {
        warningElement.classList.add(visibilityClassName);
        warningElement.classList.remove(validityClassName);
    } else {
        warningElement.classList.add(validityClassName);
    }
};
const validatePasswordCheckInput = () => {
    const warningElement = passwordCheckInput.parentNode.querySelector(':scope > .warning');
    warningElement.classList.remove(visibilityClassName);
    if (passwordInput.value !== passwordCheckInput.value) {
        warningElement.classList.add(visibilityClassName);
        warningElement.classList.remove(validityClassName);
    } else {
        warningElement.classList.add(validityClassName);
    }
};

// const inputs = [emailInput, nicknameInput, idInput, passwordInput, passwordCheckInput];
const inputs = [ // except collegeInput
    {'input': emailInput, 'validate': validateEmailInput},
    {'input': nicknameInput, 'validate': validateNicknameInput},
    {'input': idInput, 'validate': validateIdInput},
    {'input': passwordInput, 'validate': validatePasswordInput},
    {'input': passwordCheckInput, 'validate': validatePasswordCheckInput},
];

// get collegeList from server
let collegeList;
const collegeListXhr = new XMLHttpRequest();
collegeListXhr.open('POST', '/user/college-list');
collegeListXhr.onreadystatechange = () => {
    if (collegeListXhr.readyState === XMLHttpRequest.DONE) {
        if (collegeListXhr.status >= 200 && collegeListXhr.status < 300) {
            collegeList = JSON.parse(collegeListXhr.responseText);
        } else {
            alert('서버와 통신하지 못하였습니다.\n잠시 후 다시 시도해주세요.');
            window.history.back();
        }
    }
};
collegeListXhr.send();

// college search
collegeInput.addEventListener('keyup', e => {
    const keyword = collegeInput.value;
    let indexMap = new Map();
    let availableCount = 0;
    collegeList.forEach(college => {
        const index = college.indexOf(keyword);
        indexMap.set(college, index);
        if (index > -1) {
            availableCount++;
        }
    });
    if (availableCount === 0) {
        return;
    }
    registerForm.querySelectorAll(':scope > .input-container > .college').forEach(college => college.remove());
    collegeList.forEach(college => {
        let keywordIndex = indexMap.get(college);
        let keywordLength = keyword.length;
        if (keywordIndex > -1) {
            let collegeDiv = window.document.createElement('div');
            collegeDiv.classList.add('college');
            collegeDiv.style.userSelect = 'none';
            collegeDiv.innerHTML = `${college.substring(0, keywordIndex)}<b class="b">${college.substring(keywordIndex, keywordIndex + keywordLength)}</b>${college.substring(keywordIndex + keywordLength)}`;
            collegeDiv.addEventListener('click', () => {
                collegeInput.value = collegeDiv.innerText;
                registerForm.querySelectorAll(':scope > .input-container > .college').forEach(college => college.remove());
            });
            collegeInput.parentNode.append(collegeDiv);
        }
    });
});

emailInput.addEventListener('focusout', () => {
    validateEmailInput();
});

nicknameInput.addEventListener('focusout', () => {
    validateNicknameInput();
});

idInput.addEventListener('focusout', () => {
    validateIdInput();
});

passwordInput.addEventListener('focusout', () => {
    validatePasswordInput();
});

passwordCheckInput.addEventListener('focusout', () => {
    validatePasswordCheckInput();
});

registerForm.onsubmit = () => {
    if(studentClassSelect.value === '연도 선택 (학번)') {
        alert('학번을 선택해주세요.');
        return false;
    }
    const isCollegeValid = collegeList.includes(collegeInput.value);
    if (!isCollegeValid) {
        alert('올바른 학교명을 선택해주세요.');
        return false;
    }
    for (let i = 0; i < inputs.length; i++) {
        let input = inputs[i];
        if (!input['input'].parentNode.querySelector(':scope > .warning').classList.contains('valid')) {
            input['validate']();
            input['input'].focus();
            return false;
        }
    }
    return true;
};
