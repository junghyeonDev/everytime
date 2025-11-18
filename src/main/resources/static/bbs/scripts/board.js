const getBoardIndex = () => {
    const boardIndexEl = window.document.body.querySelector('[rel=board-index]');
    if(boardIndexEl == null) {
        return -1;
    } else {
        return boardIndexEl.innerText;
    }
};
const boardIndex = getBoardIndex();
const writeFormButton = window.document.body.querySelector('[rel=write-button]');
let writeState = false;
const writeForm = window.document.getElementById('write-form');

const headerBoardList = window.document.body.querySelectorAll('body > .header > .section > .sub-board > .board');
for (let i = 0; i < headerBoardList.length; i++) {
    let headerBoard = headerBoardList[i];
    if (headerBoard.dataset.boardIndex === boardIndex) {
        headerBoard.classList.add('selected');
        break;
    }
}

if (writeFormButton != null) {
    writeFormButton.addEventListener('click', () => {
        if (!writeState) {
            writeFormButton.classList.add('on');
        }
        writeFormButton.removeEventListener('click', () => {
        });
    });
}

if (writeForm != null) {
    writeForm.onsubmit = () => {
        if (writeForm['title'] !== undefined && writeForm['title'].value === '') {
            alert('제목을 입력해주세요.');
            return false;
        }
        const content = writeForm['content'].value;
        if (content === null || content === '') {
            alert('내용을 입력해주세요');
            return false;
        }
        return true;
    };
}