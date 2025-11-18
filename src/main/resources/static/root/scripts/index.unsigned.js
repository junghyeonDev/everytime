// for scroll of campus-list
const scrollDelay = 300;
let timer = null;
const setCampusListHeight = () => {
    const aside = window.document.getElementById('aside');
    let campusListHeight = aside.clientHeight - aside.querySelector(':scope > .login').clientHeight - aside.querySelector(':scope > .campus-search').clientHeight;
    aside.querySelector(':scope > .campus-list').style.height = `${campusListHeight}px`;
};

// call setCampusListHeight at the end of scroll
setTimeout(() => {
    setCampusListHeight();
}, scrollDelay);
window.addEventListener('resize', () => {
    clearTimeout(timer);
    timer = setTimeout(() => {
        setCampusListHeight();
    }, scrollDelay);
});

// college search
const campusListEl = window.document.getElementById('campus-list');
const campusList = campusListEl.querySelectorAll(':scope > .link');
const campusSearchInput = window.document.getElementById('campus-search-input');
campusSearchInput.addEventListener('keyup', () => {
    const keyword = campusSearchInput.value;
    let indexMap = new Map();
    let availableCount = 0;
    Array.from(campusList).map(x => x.querySelector(':scope > .college')).forEach(campus => {
        const index = campus.innerText.indexOf(keyword);
        indexMap.set(campus.innerText, index);
        if (index > -1) {
            availableCount++;
        }
    });
    if(availableCount === 0) {
        return;
    }
    campusListEl.innerHTML = '';
    campusList.forEach(campus => {
        const college = campus.querySelector(':scope > .college').innerText;
        const count = campus.querySelector(':scope > .count').innerText;
        let keywordIndex = indexMap.get(college);
        let keywordLength = keyword.length;
        if(keywordIndex > -1) {
            let campusEl = window.document.createElement('a');
            campusEl.innerHTML = `
                <span class="college">${college}</span>
                <span class="count">${count}</span>`;
            campusEl.classList.add('link');
            campusEl.addEventListener('click', () => {
                alert('비회원 상태 커뮤니티 구경 구현x');
            });
            campusListEl.append(campusEl);
        }
    });
});