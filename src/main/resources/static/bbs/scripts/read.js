const articleIndex = parseInt(window.document.body.querySelector('[rel=article-index]').dataset.articleIndex);

const commentForm = window.document.getElementById('comment-form');
const commentContainer = window.document.getElementById('comment-container') //.querySelector(':scope > .comment');

const like = (articleIndex, commentIndex) => {
    if (!confirm(`이 ${commentIndex === 0 ? '' : '댓'}글에 공감하십니까?`)) {
        return;
    }
    const likeXhr = new XMLHttpRequest();
    const likeFormData = new FormData();
    likeFormData.append('articleIndex', articleIndex);
    likeFormData.append('commentIndex', commentIndex);
    likeXhr.open('POST', '/bbs/like');
    likeXhr.onreadystatechange = () => {
        if (likeXhr.readyState === XMLHttpRequest.DONE) {
            if (likeXhr.status >= 200 && likeXhr.status < 300) {
                const likeResponse = JSON.parse(likeXhr.responseText);
                switch (likeResponse['result']) {
                    case 'ALREADY_LIKE':
                        alert(`이미 공감한 ${commentIndex === 0 ? '게시글' : '댓글'}입니다.`);
                        break;
                    case 'NOT_ALLOWED':
                        alert(`본인의 ${commentIndex === 0 ? '게시글' : '댓글'}에는 공감할 수 없습니다.`);
                        break;
                    case 'NOT_FOUND_ARTICLE':
                        alert('존재하지 않는 게시글입니다.');
                        break;
                    case 'NOT_FOUND_COMMENT':
                        alert('존재하지 않는 댓글입니다.');
                        break;
                    case 'NOT_LOGIN':
                        alert('로그인이 필요한 서비스입니다.');
                        break;
                    case 'SUCCESS':
                        if (commentIndex === 0) {
                            const articleLikeCount = window.document.body.querySelector('[rel=article-like-count]');
                            articleLikeCount.innerText = parseInt(articleLikeCount.innerText) + 1;
                        } else {
                            const commentLike = window.document.body.querySelector(`[rel=comment-like][data-comment-index="${commentIndex}"]`);
                            commentLike.parentNode.classList.remove('invisible');
                            commentLike.innerText = parseInt(commentLike.innerText) + 1;
                        }
                        break;
                    default:
                        alert('알 수 없는 이유로 공감하지 못했습니다.');
                        break;
                }
            } else {
                alert('서버와 통신하지 못했습니다.\n\n잠시 후 다시 시도해주세요.');
            }
        }
    };
    likeXhr.send(likeFormData);
};
const scrap = (articleIndex) => {
    if (!confirm(`이 글을 스크랩하시겠습니까?`)) {
        return;
    }
    const scrapXhr = new XMLHttpRequest();
    const scrapFormData = new FormData();
    scrapFormData.append('articleIndex', articleIndex);
    scrapXhr.open('POST', '/bbs/scrap');
    scrapXhr.onreadystatechange = () => {
        if (scrapXhr.readyState === XMLHttpRequest.DONE) {
            if (scrapXhr.status >= 200 && scrapXhr.status < 300) {
                const scrapResponse = JSON.parse(scrapXhr.responseText);
                switch (scrapResponse['result']) {
                    case 'ALREADY_SCRAP':
                        alert('이미 공감한 게시글입니다.');
                        break;
                    case 'NOT_ALLOWED':
                        alert(`본인의 게시글은 스크랩할 수 없습니다.`);
                        break;
                    case 'NOT_FOUND_ARTICLE':
                        alert('존재하지 않는 게시글입니다.');
                        break;
                    case 'NOT_LOGIN':
                        alert('로그인이 필요한 서비스입니다.');
                        break;
                    case 'SUCCESS':
                        alert('해당 게시글을 스크랩했습니다.');
                        const articleScrapCount = window.document.body.querySelector('[rel=article-scrap-count]');
                        articleScrapCount.innerText = parseInt(articleScrapCount.innerText) + 1;
                        break;
                    default:
                        alert('알 수 없는 이유로 공감하지 못했습니다.');
                        break;
                }
            } else {
                alert('서버와 통신하지 못했습니다.\n\n잠시 후 다시 시도해주세요.');
            }
        }
    };
    scrapXhr.send(scrapFormData);
};
const deleteFunction = (articleIndex, commentIndex) => {
    if (!confirm(`이 ${commentIndex === 0 ? '' : '댓'}글을 삭제하시겠습니까?`)) {
        return;
    }
    const deleteXhr = new XMLHttpRequest();
    const deleteFormData = new FormData();
    if (commentIndex === 0) { // delete article
        deleteFormData.append('index', articleIndex);
        deleteXhr.open('POST', '/bbs/article/delete');
    } else { // delete comment
        deleteFormData.append('articleIndex', articleIndex);
        deleteFormData.append('index', commentIndex);
        deleteXhr.open('POST', '/bbs/comment/delete');
    }
    deleteXhr.onreadystatechange = () => {
        if (deleteXhr.readyState === XMLHttpRequest.DONE) {
            if (deleteXhr.status >= 200 && deleteXhr.status < 300) {
                const deleteResponse = JSON.parse(deleteXhr.responseText);
                switch (deleteResponse['result']) {
                    case 'NOT_ALLOWED':
                        alert(`본인의 ${commentIndex === 0 ? '게시글' : '댓글'}만 삭제할 수 있습니다.`);
                        break;
                    case 'NOT_FOUND':
                        alert(`존재하지 않는 ${commentIndex === 0 ? '게시글' : '댓글'}게시글입니다.`);
                        break;
                    case 'NOT_LOGIN':
                        alert('로그인이 필요한 서비스입니다.');
                        break;
                    case 'SUCCESS':
                        if (commentIndex === 0) {
                            alert('게시글을 삭제하였습니다.');
                            window.location.href = window.document.body.querySelector('[rel=boardListURI]').innerText;
                        } else {
                            alert('댓글을 삭제하였습니다.');
                            window.location.reload();
                        }
                        break;
                    default:
                        alert('알 수 없는 이유로 삭제하지 못했습니다.');
                        break;
                }
            } else {
                alert('서버와 통신하지 못했습니다.\n\n잠시 후 다시 시도해주세요.');
            }
        }
    };
    deleteXhr.send(deleteFormData);
};
const commentWrite = (form) => {
    const content = form['content'].value;
    form['content'].value = '';
    if (content === '') {
        alert('내용을 입력해주세요.');
        return false;
    }
    const commentFormData = new FormData();
    commentFormData.append('parentIndex', form['parentIndex'].value);
    commentFormData.append('articleIndex', articleIndex.toString());
    commentFormData.append('content', content);
    commentFormData.append('stringAnonymous', form['isAnonymous'].checked ? 'true' : 'false');

    const commentWriteXhr = new XMLHttpRequest();
    commentWriteXhr.open('POST', `/bbs/comment/write`);
    commentWriteXhr.onreadystatechange = () => {
        if (commentWriteXhr.readyState === XMLHttpRequest.DONE) {
            if (commentWriteXhr.status >= 200 && commentWriteXhr.status < 300) {
                const commentWriteResponse = JSON.parse(commentWriteXhr.responseText)
                switch (commentWriteResponse['result']) {
                    case 'ILLEGAL':
                        alert('내용을 입력하세요.');
                        break;
                    case 'NOT_ALLOWED':
                        alert('댓글 작성 권한이 없습니다.');
                        form['content'].value = content;
                        break;
                    case 'NOT_FOUND':
                        alert('존재하지 않는 게시글입니다.');
                        form['content'].value = content;
                        break;
                    case 'NOT_LOGIN':
                        alert('로그인이 필요한 서비스입니다.');
                        form['content'].value = content;
                        break;
                    case 'SUCCESS':
                        window.location.reload();
                        break;
                    default:
                        alert('알 수 없는 이유로 댓글을 작성하지 못했습니다.');
                        form['content'].value = '';
                }
            } else {
                alert('서버와 통신하지 못했습니다.\n\n잠시 후 다시 시도해주세요.');
                form['content'].focus();
            }
        }
    };
    commentWriteXhr.send(commentFormData);
    return false;
};

window.document.body.querySelectorAll('[rel=reply-button]').forEach(button => {
    button.addEventListener('click', () => {
        const parentIndex = button.parentNode.dataset.commentIndex;
        if (window.document.body.querySelector(`body > .main > .content > .content > .comment-container > .comment-form[data-parent-index="${parentIndex}"]`) !== null) {
            return;
        }
        let commentReplyForm = window.document.createElement('form');
        commentReplyForm.method = 'post';
        commentReplyForm.classList.add('comment-form');
        commentReplyForm.setAttribute('data-parent-index', parentIndex);
        commentReplyForm.innerHTML = `
        <input type="hidden" name="parentIndex" value="">
        <label class="label comment">
            <input class="comment-input" name="content" type="text" placeholder="댓글을 입력하세요.">
        </label>
        <label class="label anonymous">
            <input class="checkbox" name="isAnonymous" type="checkbox">
            <i class="icon fa-solid fa-check"></i>
            <span class="text">익명</span>
        </label>
        <label class="submit">
            <input class="submit-button" type="submit" value="">
            <i class="icon fa-solid fa-pen"></i>
        </label>`;
        commentReplyForm.onsubmit = () => {
            commentWrite(commentReplyForm);
            return false;
        };
        commentReplyForm['parentIndex'].value = parentIndex;
        const children = window.document.body.querySelectorAll(`body > .main > .content > .content > .comment-container > .comment.child[data-parent-index="${parentIndex}"]`);
        if (children.length === 0) {
            window.document.body.querySelector(`body > .main > .content > .content > .comment-container > .comment[data-index="${parentIndex}"]`).after(commentReplyForm);
        } else {
            children[children.length - 1].after(commentReplyForm);
        }
    });
});

window.document.body.querySelectorAll('[rel=like-button]').forEach(button => {
    button.addEventListener('click', () => {
        like(articleIndex, parseInt(button.parentNode.dataset.commentIndex));
    });
});

window.document.body.querySelector('[rel=scrap-button]').addEventListener('click', () => {
    scrap(articleIndex);
});

window.document.body.querySelectorAll('[rel=delete-button]').forEach(button => {
    button.addEventListener('click', () => {
        deleteFunction(articleIndex, parseInt(button.parentNode.dataset.commentIndex));
    });
});

commentForm.onsubmit = () => {
    commentWrite(commentForm);
    return false;
};
